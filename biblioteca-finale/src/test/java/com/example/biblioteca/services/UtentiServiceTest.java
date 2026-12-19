package com.example.biblioteca.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.example.biblioteca.dto.UtenteDto;
import com.example.biblioteca.dto.UtenteRichiestaDto;
import com.example.biblioteca.exceptions.ConflittoException;
import com.example.biblioteca.exceptions.NonTrovatoException;
import com.example.biblioteca.exceptions.RichiestaNonValidaException;
import com.example.biblioteca.model.Utente;
import com.example.biblioteca.repositories.UtenteRepository;

/*
 * Test di UtentiService: lettura, iscrizione, modifica (CONTRATTO-API.md
 * par. 3.3 e 3.4).
 *
 * Il DTO si controlla CAMPO PER CAMPO: i componenti del record UtenteDto
 * sono in gran parte String, e uno scambio nel costruttore (cognome al
 * posto di nome) compila senza errori. Solo un'asserzione per campo lo
 * rivela.
 *
 * I test che SCRIVONO sono annotati con @Transactional: alla fine del test
 * la transazione si annulla (rollback) e il database resta com'era. La
 * transazione del service si unisce a quella del test.
 * I test di sola lettura restano senza @Transactional: il service deve
 * funzionare da solo, come quando lo chiama il controller.
 *
 * Attesi: utente 1 dello schema BIBLIOTECA appena caricato.
 */
@SpringBootTest
public class UtentiServiceTest {
    private final UtentiService service;
    // per rileggere cio' che il service ha scritto
    private final UtenteRepository repo;
    private static final Logger logger = LoggerFactory.getLogger(UtentiServiceTest.class);

    public UtentiServiceTest(UtentiService service, UtenteRepository repo) {
        this.service = service;
        this.repo = repo;
    }

    // utente esistente: ogni campo del DTO ha il valore della riga 1
    @Test
    void testLeggi() {
        UtenteDto dto = service.leggi(1);
        logger.info("--- {}", dto);

        assertEquals(1, dto.id());
        assertEquals("Laura", dto.nome());
        assertEquals("Moretti", dto.cognome());
        assertEquals("laura.moretti1@example.org", dto.email());
        // il codice del TipoUtente collegato, non l'oggetto
        assertEquals("STUDENTE", dto.tipo());
    }

    // utente inesistente: NonTrovatoException, che l'advice traduce in 404
    @Test
    void testLeggiInesistente() {
        NonTrovatoException ex = assertThrows(NonTrovatoException.class,
                () -> service.leggi(999999));

        logger.info("--- {}", ex.getMessage());
        assertEquals("Utente 999999 non trovato", ex.getMessage());
    }

    /*
     * Iscrizione riuscita: id assegnato dal database, date calcolate dal
     * server (oggi e fra un anno), riga ritrovata per email.
     */
    @Test
    @Transactional
    void testIscrivi() {
        UtenteRichiestaDto richiesta = new UtenteRichiestaDto(
                "Bianca", "Pani", "bianca.pani.test@example.org", "STUDENTE");

        UtenteDto dto = service.iscrivi(richiesta);
        logger.info("--- {}", dto);

        assertNotNull(dto.id()); // IDENTITY: lo assegna il database
        assertEquals("Bianca", dto.nome());
        assertEquals("Pani", dto.cognome());
        assertEquals("bianca.pani.test@example.org", dto.email());
        assertEquals("STUDENTE", dto.tipo());
        assertEquals(LocalDate.now(), dto.dataIscrizione());
        assertEquals(LocalDate.now().plusYears(1), dto.scadenzaTessera());

        // la riga c'e', con lo stesso id
        Optional<Utente> letto = repo.findByEmail("bianca.pani.test@example.org");
        assertTrue(letto.isPresent());
        assertEquals(dto.id(), letto.get().getIdUtente());
    }

    // email gia' usata (quella dell'utente 1): ConflittoException, cioe' 409
    @Test
    @Transactional
    void testIscriviEmailGiaUsata() {
        UtenteRichiestaDto richiesta = new UtenteRichiestaDto(
                "Bianca", "Pani", "laura.moretti1@example.org", "STUDENTE");

        ConflittoException ex = assertThrows(ConflittoException.class,
                () -> service.iscrivi(richiesta));

        logger.info("--- {}", ex.getMessage());
        assertEquals("Email laura.moretti1@example.org gia' usata da un altro utente", ex.getMessage());
    }

    /*
     * Tipo che non esiste in TIPI_UTENTE: RichiestaNonValidaException, cioe'
     * 400. Anche "studente" minuscolo: la chiave si confronta cosi' com'e'.
     */
    @Test
    @Transactional
    void testIscriviTipoInesistente() {
        UtenteRichiestaDto ospite = new UtenteRichiestaDto(
                "Bianca", "Pani", "bianca.pani.test@example.org", "OSPITE");
        RichiestaNonValidaException ex = assertThrows(RichiestaNonValidaException.class,
                () -> service.iscrivi(ospite));
        logger.info("--- {}", ex.getMessage());
        assertEquals("Tipo utente OSPITE non previsto.", ex.getMessage());

        UtenteRichiestaDto minuscolo = new UtenteRichiestaDto(
                "Bianca", "Pani", "bianca.pani.test@example.org", "studente");
        assertThrows(RichiestaNonValidaException.class,
                () -> service.iscrivi(minuscolo));
    }

    /*
     * Modifica riuscita, con la STESSA email dell'utente 1: non e' un
     * conflitto, l'email e' sua. Le date non cambiano.
     */
    @Test
    @Transactional
    void testModifica() {
        UtenteDto prima = service.leggi(1);
        UtenteRichiestaDto richiesta = new UtenteRichiestaDto(
                "Laura Maria", "Moretti", "laura.moretti1@example.org", "DOCENTE");

        UtenteDto dto = service.modifica(1, richiesta);
        logger.info("--- {}", dto);

        assertEquals(1, dto.id());
        assertEquals("Laura Maria", dto.nome());
        assertEquals("DOCENTE", dto.tipo());
        assertEquals(prima.dataIscrizione(), dto.dataIscrizione());
        assertEquals(prima.scadenzaTessera(), dto.scadenzaTessera());
    }

    /*
     * Email di un ALTRO utente: ConflittoException (409). L'email
     * dell'utente 2 si legge dal service: il test non dipende da un valore
     * scritto qui.
     */
    @Test
    @Transactional
    void testModificaEmailDiAltroUtente() {
        String emailAltro = service.leggi(2).email();
        UtenteRichiestaDto richiesta = new UtenteRichiestaDto(
                "Laura", "Moretti", emailAltro, "STUDENTE");

        ConflittoException ex = assertThrows(ConflittoException.class,
                () -> service.modifica(1, richiesta));

        logger.info("--- {}", ex.getMessage());
        assertEquals("Email " + emailAltro + " gia' usata da un altro utente", ex.getMessage());
    }

    // utente inesistente: 404, anche se il tipo e' sbagliato (prima l'utente)
    @Test
    @Transactional
    void testModificaInesistente() {
        UtenteRichiestaDto richiesta = new UtenteRichiestaDto(
                "Bianca", "Pani", "bianca.pani.test@example.org", "OSPITE");

        NonTrovatoException ex = assertThrows(NonTrovatoException.class,
                () -> service.modifica(999999, richiesta));

        logger.info("--- {}", ex.getMessage());
        assertEquals("Utente 999999 non trovato", ex.getMessage());
    }
}
