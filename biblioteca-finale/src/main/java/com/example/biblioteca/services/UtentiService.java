package com.example.biblioteca.services;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.biblioteca.dto.UtenteDto;
import com.example.biblioteca.dto.UtenteRichiestaDto;
import com.example.biblioteca.exceptions.ConflittoException;
import com.example.biblioteca.exceptions.NonTrovatoException;
import com.example.biblioteca.exceptions.RichiestaNonValidaException;
import com.example.biblioteca.model.TipoUtente;
import com.example.biblioteca.model.Utente;
import com.example.biblioteca.repositories.TipoUtenteRepository;
import com.example.biblioteca.repositories.UtenteRepository;

/*
 * Utenti: iscrizione, lettura, modifica.
 * CONTRATTO-API.md par. 3.3 e 3.4.
 */
@Service
public class UtentiService {

    private final UtenteRepository repo;
    private final TipoUtenteRepository tipiRepo;

    public UtentiService(UtenteRepository repo, TipoUtenteRepository tipiRepo) {
        this.repo = repo;
        this.tipiRepo = tipiRepo;
    }

    /*
     * Iscrizione. Il server imposta le date: iscrizione oggi, tessera
     * valida per un anno.
     */
    @Transactional
    public UtenteDto iscrivi(UtenteRichiestaDto richiesta) {
        // email gia' usata? Lo dice anche il vincolo UQ_UTENTI_EMAIL, ma
        // il controllo qui da' un messaggio chiaro
        if (repo.findByEmail(richiesta.email()).isPresent()) {
            throw new ConflittoException("Email " + richiesta.email() + " gia' usata da un altro utente");
        }

        Utente u = new Utente();
        u.setNome(richiesta.nome());
        u.setCognome(richiesta.cognome());
        u.setEmail(richiesta.email());
        u.setTipo(leggiTipo(richiesta.tipo()));
        u.setDataIscrizione(LocalDate.now());
        u.setScadenzaTessera(LocalDate.now().plusYears(1));

        u = repo.save(u);
        return toDto(u);
    }

    @Transactional(readOnly = true)
    public UtenteDto leggi(Integer id) {
        return toDto(trova(id));
    }

    /*
     * Modifica di nome, cognome, email e tipo. Le date non cambiano.
     * Nessun save(): l'entity e' managed, l'UPDATE parte al commit.
     */
    @Transactional
    public UtenteDto modifica(Integer id, UtenteRichiestaDto richiesta) {
        Utente u = trova(id);

        // l'email puo' restare la stessa, ma non puo' essere quella di un altro
        Optional<Utente> conStessaEmail = repo.findByEmail(richiesta.email());
        if (conStessaEmail.isPresent() && !conStessaEmail.get().getIdUtente().equals(id)) {
            throw new ConflittoException("Email " + richiesta.email() + " gia' usata da un altro utente");
        }

        u.setNome(richiesta.nome());
        u.setCognome(richiesta.cognome());
        u.setEmail(richiesta.email());
        u.setTipo(leggiTipo(richiesta.tipo()));
        return toDto(u);
    }

    /*
     * L'utente con quell'id, oppure NonTrovatoException (404).
     * Pubblico: lo usa anche PrestitiService.
     */
    public Utente trova(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new NonTrovatoException("Utente " + id + " non trovato"));
    }

    public UtenteDto toDto(Utente u) {
        return new UtenteDto(
                u.getIdUtente(),
                u.getNome(),
                u.getCognome(),
                u.getEmail(),
                u.getTipo().getCodiceTipo(),
                u.getDataIscrizione(),
                u.getScadenzaTessera());
    }

    /*
     * Il TipoUtente con quel codice, oppure RichiestaNonValidaException (400).
     * 400 e non 404: la risorsa dell'indirizzo e' l'utente; un tipo che non
     * esiste in TIPI_UTENTE e' un dato sbagliato nella richiesta.
     * Il confronto sulla chiave distingue maiuscole e minuscole.
     */
    private TipoUtente leggiTipo(String codice) {
        return tipiRepo.findById(codice)
                .orElseThrow(() -> new RichiestaNonValidaException("Tipo utente " + codice + " non previsto."));
    }
}
