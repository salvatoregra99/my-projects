package com.example.biblioteca.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.example.biblioteca.dto.ConservazioneRichiestaDto;
import com.example.biblioteca.dto.EsemplareDto;
import com.example.biblioteca.dto.EsemplareRichiestaDto;
import com.example.biblioteca.exceptions.NonTrovatoException;
import com.example.biblioteca.model.Esemplare;
import com.example.biblioteca.model.StatoConservazione;
import com.example.biblioteca.repositories.EsemplareRepository;

/*
 * Test di EsemplariService: nuovo esemplare e cambio di conservazione
 * (CONTRATTO-API.md par. 3.9 e 3.10).
 *
 * Tutti i test scrivono, o potrebbero scrivere: @Transactional, quindi
 * rollback alla fine. Nota: il rollback annulla le righe, NON il contatore
 * della colonna IDENTITY. Dopo questi test il prossimo esemplare inserito
 * dall'applicazione riceve un id piu' alto di 20026: vale la regola del
 * codice, non il numero.
 *
 * Attesi: pubblicazione 5 con INV0000011 (BUONO) e INV0000012
 * (DANNEGGIATO), nessuno dei due in prestito (SELECT del 2026-12-02).
 */
@SpringBootTest
public class EsemplariServiceTest {
    private final EsemplariService service;
    // per rileggere cio' che il service ha scritto
    private final EsemplareRepository repo;
    private static final Logger logger = LoggerFactory.getLogger(EsemplariServiceTest.class);

    public EsemplariServiceTest(EsemplariService service, EsemplareRepository repo) {
        this.service = service;
        this.repo = repo;
    }

    /*
     * Nuovo esemplare della pubblicazione 5. Il codice e' "INV" + id a sette
     * cifre: l'id non si conosce prima, quindi l'atteso si calcola dall'id
     * restituito.
     */
    @Test
    @Transactional
    void testNuovo() {
        EsemplareDto dto = service.nuovo(5, new EsemplareRichiestaDto("SCA-013-2"));
        logger.info("--- {}", dto);

        assertNotNull(dto.id());
        assertEquals("INV%07d".formatted(dto.id()), dto.codiceInventario());
        assertEquals("SCA-013-2", dto.collocazione());
        assertEquals(StatoConservazione.BUONO, dto.conservazione());
        assertTrue(dto.disponibile());

        // nel database: stesso codice (non il provvisorio TMP...) e data di oggi
        Esemplare letto = repo.findById(dto.id()).orElseThrow();
        assertEquals(dto.codiceInventario(), letto.getCodiceInventario());
        assertEquals(LocalDate.now(), letto.getDataAcquisto());
    }

    // corpo vuoto ({}): la collocazione e' facoltativa
    @Test
    @Transactional
    void testNuovoSenzaCollocazione() {
        EsemplareDto dto = service.nuovo(5, new EsemplareRichiestaDto(null));

        assertNull(dto.collocazione());
        assertTrue(dto.codiceInventario().startsWith("INV"));
    }

    // pubblicazione inesistente: 404
    @Test
    @Transactional
    void testNuovoPubblicazioneInesistente() {
        NonTrovatoException ex = assertThrows(NonTrovatoException.class,
                () -> service.nuovo(999999, new EsemplareRichiestaDto(null)));

        logger.info("--- {}", ex.getMessage());
        assertEquals("Pubblicazione 999999 non trovata", ex.getMessage());
    }

    /*
     * INV0000012 (esemplare 12) da DANNEGGIATO a BUONO: diventa disponibile.
     * Nessun save nel service: la riga si aggiorna per dirty checking.
     * findById nella stessa transazione restituisce l'entity gia' modificata.
     */
    @Test
    @Transactional
    void testCambiaConservazione() {
        EsemplareDto dto = service.cambiaConservazione(12,
                new ConservazioneRichiestaDto(StatoConservazione.BUONO));
        logger.info("--- {}", dto);

        assertEquals("INV0000012", dto.codiceInventario());
        assertEquals(StatoConservazione.BUONO, dto.conservazione());
        assertTrue(dto.disponibile());
        assertEquals(StatoConservazione.BUONO, repo.findById(12).orElseThrow().getConservazione());
    }

    // ritiro: RITIRATO, non disponibile; l'esemplare non si cancella
    @Test
    @Transactional
    void testRitiro() {
        EsemplareDto dto = service.cambiaConservazione(11,
                new ConservazioneRichiestaDto(StatoConservazione.RITIRATO));

        assertEquals(StatoConservazione.RITIRATO, dto.conservazione());
        assertFalse(dto.disponibile());
        assertTrue(repo.existsById(11));
    }

    // esemplare inesistente: 404
    @Test
    @Transactional
    void testCambiaConservazioneInesistente() {
        NonTrovatoException ex = assertThrows(NonTrovatoException.class,
                () -> service.cambiaConservazione(999999,
                        new ConservazioneRichiestaDto(StatoConservazione.BUONO)));

        logger.info("--- {}", ex.getMessage());
        assertEquals("Esemplare 999999 non trovato", ex.getMessage());
    }
}
