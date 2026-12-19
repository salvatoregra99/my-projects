package com.example.biblioteca.services;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.biblioteca.dto.ConservazioneRichiestaDto;
import com.example.biblioteca.dto.EsemplareDto;
import com.example.biblioteca.dto.EsemplareRichiestaDto;
import com.example.biblioteca.exceptions.NonTrovatoException;
import com.example.biblioteca.model.Esemplare;
import com.example.biblioteca.model.Pubblicazione;
import com.example.biblioteca.model.StatoConservazione;
import com.example.biblioteca.repositories.EsemplareRepository;
import com.example.biblioteca.repositories.PrestitoRepository;
import com.example.biblioteca.repositories.PubblicazioneRepository;

/*
 * Acquisti: nuovo esemplare e cambio di conservazione.
 * CONTRATTO-API.md par. 3.9 e 3.10.
 */
@Service
public class EsemplariService {

    private final EsemplareRepository repo;
    private final PubblicazioneRepository pubblicazioniRepo;
    private final PrestitoRepository prestitiRepo;

    public EsemplariService(EsemplareRepository repo, PubblicazioneRepository pubblicazioniRepo,
            PrestitoRepository prestitiRepo) {
        this.repo = repo;
        this.pubblicazioniRepo = pubblicazioniRepo;
        this.prestitiRepo = prestitiRepo;
    }

    /*
     * Nuova copia di una pubblicazione.
     * Il codice di inventario e' "INV" + id a sette cifre, ma l'id lo
     * assegna il database all'INSERT (IDENTITY) e la colonna non puo'
     * restare vuota. Quindi, nella stessa transazione:
     *   1) codice provvisorio, unico, entro i 20 caratteri della colonna;
     *   2) save(): con IDENTITY Hibernate esegue subito l'INSERT, e l'id c'e';
     *   3) codice definitivo: l'UPDATE parte da solo al commit.
     */
    @Transactional
    public EsemplareDto nuovo(Integer idPubblicazione, EsemplareRichiestaDto richiesta) {
        Pubblicazione pubblicazione = pubblicazioniRepo.findById(idPubblicazione)
                .orElseThrow(() -> new NonTrovatoException(
                        "Pubblicazione " + idPubblicazione + " non trovata"));

        Esemplare e = new Esemplare();
        e.setPubblicazione(pubblicazione);
        e.setCollocazione(richiesta.collocazione());
        e.setDataAcquisto(LocalDate.now());
        e.setConservazione(StatoConservazione.BUONO);

        e.setCodiceInventario("TMP" + System.nanoTime());           // 1
        e = repo.save(e);                                            // 2
        e.setCodiceInventario("INV%07d".formatted(e.getIdEsemplare()));      // 3

        return toDto(e);
    }

    /*
     * Cambio dello stato di conservazione. RITIRATO e' il ritiro: un
     * esemplare non si cancella mai, perche' ha uno storico di prestiti.
     * Nessun save(): l'entity letta in transazione e' "managed", e la
     * modifica arriva al database da sola al commit (dirty checking).
     */
    @Transactional
    public EsemplareDto cambiaConservazione(Integer id, ConservazioneRichiestaDto richiesta) {
        Esemplare e = repo.findById(id)
                .orElseThrow(() -> new NonTrovatoException("Esemplare " + id + " non trovato"));
        e.setConservazione(richiesta.conservazione());
        return toDto(e);
    }

    /*
     * Entity -> DTO. Disponibile = conservazione BUONO e nessun prestito
     * aperto. Usato anche da PubblicazioniService per il dettaglio.
     */
    public EsemplareDto toDto(Esemplare e) {
        boolean disponibile = e.getConservazione() == StatoConservazione.BUONO
                && !prestitiRepo.existsByEsemplareIdEsemplareAndDataRestituzioneIsNull(e.getIdEsemplare());
        return new EsemplareDto(
                e.getIdEsemplare(),
                e.getCodiceInventario(),
                e.getCollocazione(),
                e.getConservazione(),
                disponibile);
    }
}
