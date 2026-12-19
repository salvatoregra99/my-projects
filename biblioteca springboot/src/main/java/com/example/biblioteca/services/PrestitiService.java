package com.example.biblioteca.services;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.biblioteca.dto.PaginaDto;
import com.example.biblioteca.dto.PrestitoDto;
import com.example.biblioteca.dto.PrestitoRichiestaDto;
import com.example.biblioteca.exceptions.ConflittoException;
import com.example.biblioteca.exceptions.NonTrovatoException;
import com.example.biblioteca.exceptions.RegolaPrestitoException;
import com.example.biblioteca.model.Esemplare;
import com.example.biblioteca.model.Prestito;
import com.example.biblioteca.model.StatoConservazione;
import com.example.biblioteca.model.TipoUtente;
import com.example.biblioteca.model.Utente;
import com.example.biblioteca.repositories.EsemplareRepository;
import com.example.biblioteca.repositories.PrestitoRepository;

/*
 * Prestiti: apertura, restituzione, elenchi.
 * CONTRATTO-API.md par. 3.5 - 3.8.
 */
@Service
public class PrestitiService {

    private final PrestitoRepository repo;
    private final EsemplareRepository esemplariRepo;
    private final UtentiService utentiService;

    public PrestitiService(PrestitoRepository repo, EsemplareRepository esemplariRepo,
            UtentiService utentiService) {
        this.repo = repo;
        this.esemplariRepo = esemplariRepo;
        this.utentiService = utentiService;
    }

    /*
     * Apertura di un prestito. I controlli sono nell'ordine del contratto
     * (par. 3.6): ci si ferma al primo che fallisce.
     */
    @Transactional
    public PrestitoDto apri(PrestitoRichiestaDto richiesta) {
        LocalDate oggi = LocalDate.now();

        // 1) l'utente esiste (404)
        Utente utente = utentiService.trova(richiesta.idUtente());

        // 2) l'esemplare esiste (404)
        Esemplare esemplare = esemplariRepo.findById(richiesta.idEsemplare())
                .orElseThrow(() -> new NonTrovatoException(
                        "Esemplare " + richiesta.idEsemplare() + " non trovato"));

        // 3) l'esemplare e' in buono stato (409)
        if (esemplare.getConservazione() != StatoConservazione.BUONO) {
            throw new ConflittoException("L'esemplare " + esemplare.getCodiceInventario()
                    + " non e' prestabile (" + esemplare.getConservazione() + ")");
        }

        // 4) l'esemplare non e' gia' in prestito (409)
        if (repo.existsByEsemplareIdEsemplareAndDataRestituzioneIsNull(esemplare.getIdEsemplare())) {
            throw new ConflittoException("L'esemplare " + esemplare.getCodiceInventario()
                    + " e' gia' in prestito");
        }

        // 5) la tessera non e' scaduta (422): valida fino al giorno di scadenza compreso
        if (utente.getScadenzaTessera().isBefore(oggi)) {
            throw new RegolaPrestitoException("La tessera di " + nomeCompleto(utente)
                    + " e' scaduta il " + utente.getScadenzaTessera());
        }

        // 6) l'utente e' sotto il limite del suo tipo (422)
        TipoUtente tipo = utente.getTipo();
        long aperti = repo.countByUtenteIdUtenteAndDataRestituzioneIsNull(utente.getIdUtente());
        if (aperti >= tipo.getMaxPrestiti()) {
            throw new RegolaPrestitoException(nomeCompleto(utente) + " ha gia' " + aperti
                    + " prestiti aperti (limite " + tipo.getCodiceTipo() + ": "
                    + tipo.getMaxPrestiti() + ")");
        }

        // tutto in regola: le date le calcola il server
        Prestito p = new Prestito();
        p.setUtente(utente);
        p.setEsemplare(esemplare);
        p.setDataPrestito(oggi);
        p.setDataScadenza(oggi.plusDays(tipo.getGiorniPrestito()));
        p.setDataRestituzione(null);

        // Se due richieste arrivano insieme sullo stesso esemplare, il
        // controllo 4 puo' passare per entrambe: allora e' il vincolo
        // UQ_PRESTITI_APERTI del database a fermare la seconda, e
        // GestoreErrori traduce l'eccezione in un 409.
        p = repo.save(p);
        return toDto(p);
    }

    /*
     * Restituzione: imposta la data di oggi. Un prestito gia' chiuso
     * non si restituisce due volte (409).
     */
    @Transactional
    public PrestitoDto restituisci(Integer id) {
        Prestito p = repo.findById(id)
                .orElseThrow(() -> new NonTrovatoException("Prestito " + id + " non trovato"));

        if (p.getDataRestituzione() != null) {
            throw new ConflittoException("Il prestito " + id + " e' gia' stato restituito il "
                    + p.getDataRestituzione());
        }

        p.setDataRestituzione(LocalDate.now());
        return toDto(p);
    }

    /*
     * Prestiti di un utente, dal piu' recente; con aperti = true solo
     * quelli non ancora restituiti. Lista semplice, non paginata.
     */
    @Transactional(readOnly = true)
    public List<PrestitoDto> diUtente(Integer idUtente, boolean aperti) {
        utentiService.trova(idUtente); // 404 se l'utente non esiste

        List<Prestito> prestiti;
        if (aperti) {
            prestiti = repo.findByUtenteIdUtenteAndDataRestituzioneIsNullOrderByDataPrestitoDesc(idUtente);
        } else {
            prestiti = repo.findByUtenteIdUtenteOrderByDataPrestitoDesc(idUtente);
        }

        /*
         * Da lista di entity a lista di DTO con uno stream:
         *   stream()        scorre i prestiti uno per uno
         *   map(this::toDto) converte ciascuno (equivale a p -> toDto(p))
         *   toList()        raccoglie i risultati in una List, nello stesso ordine
         * Lo stesso lavoro, con un for, e' in PubblicazioniService.dettaglio.
         */
        return prestiti.stream()
                .map(this::toDto)
                .toList();
    }

    /*
     * Prestiti non restituiti con la scadenza prima di oggi, a pagine.
     * L'ordine e' nel nome del metodo del repository (OrderByDataScadenza):
     * nella richiesta di pagina nessun ordinamento in piu'.
     */
    @Transactional(readOnly = true)
    public PaginaDto<PrestitoDto> scaduti(int page, int size) {
        Page<Prestito> trovati = repo.findByDataRestituzioneIsNullAndDataScadenzaBeforeOrderByDataScadenza(
                LocalDate.now(), Paginazione.richiesta(page, size, Sort.unsorted()));
        return PaginaDto.da(trovati.map(p -> toDto(p)));
    }

    // Entity -> DTO "appiattito" (CONTRATTO-API.md par. 2.4)
    private PrestitoDto toDto(Prestito p) {
        Utente u = p.getUtente();
        Esemplare e = p.getEsemplare();
        return new PrestitoDto(
                p.getIdPrestito(),
                u.getIdUtente(),
                nomeCompleto(u),
                e.getIdEsemplare(),
                e.getCodiceInventario(),
                e.getPubblicazione().getTitolo(),
                p.getDataPrestito(),
                p.getDataScadenza(),
                p.getDataRestituzione());
    }

    private String nomeCompleto(Utente u) {
        return u.getNome() + " " + u.getCognome();
    }
}
