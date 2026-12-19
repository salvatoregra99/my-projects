package com.example.biblioteca.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.example.biblioteca.dto.PaginaDto;
import com.example.biblioteca.dto.PrestitoDto;
import com.example.biblioteca.dto.PrestitoRichiestaDto;
import com.example.biblioteca.exceptions.ConflittoException;
import com.example.biblioteca.exceptions.NonTrovatoException;
import com.example.biblioteca.exceptions.RegolaPrestitoException;

/*
 * Test di PrestitiService: prestiti di un utente, apertura con le sei
 * regole, restituzione, scaduti (CONTRATTO-API.md par. 3.5 - 3.8).
 *
 * Le regole dell'apertura si provano UNA PER TEST, ciascuna con righe
 * che violano quella regola e rispettano tutte le precedenti: il service
 * si ferma al primo controllo che fallisce (CONTRATTO-API.md par. 3.6).
 *
 * Righe usate (SELECT del 2026-12-02, schema appena caricato):
 *   utente 1    Laura Moretti, STUDENTE (max 5), 2 prestiti aperti, tessera valida
 *   utente 10   Marco Vitale, tessera scaduta il 2020-12-06, nessun prestito aperto
 *   utente 123  Elena Conte, ESTERNO (max 3), 3 prestiti aperti, tessera valida
 *   esemplare 11  INV0000011, BUONO, libero
 *   esemplare 12  INV0000012, DANNEGGIATO
 *   esemplare 3   INV0000003, BUONO, in prestito
 *   prestito 117680  aperto (utente 1)
 *   prestito 5081    restituito il 2023-12-18
 *
 * I test che scrivono hanno @Transactional: rollback alla fine.
 */
@SpringBootTest
public class PrestitiServiceTest {
    private final PrestitiService service;
    private static final Logger logger = LoggerFactory.getLogger(PrestitiServiceTest.class);

    public PrestitiServiceTest(PrestitiService service) {
        this.service = service;
    }

    // ------------------------------------------------------------------
    // prestiti di un utente
    // ------------------------------------------------------------------

    /*
     * Prestiti aperti dell'utente 1: due, dal piu' recente. I campi
     * "appiattiti" arrivano dalle entity collegate (uno e due salti).
     */
    @Test
    void testDiUtenteAperti() {
        List<PrestitoDto> aperti = service.diUtente(1, true);
        logger.info("--- aperti: {}", aperti);

        assertEquals(2, aperti.size());
        PrestitoDto primo = aperti.get(0);
        assertEquals(117680, primo.id());
        assertEquals("Laura Moretti", primo.utente()); // nome + " " + cognome
        assertEquals("INV0007580", primo.codiceInventario()); // un salto: esemplare
        assertEquals("La regola del ritorno: studi e ricerche", primo.titolo()); // due salti
        assertNull(primo.dataRestituzione());
    }

    // tutti i prestiti dell'utente 1: 34, dal piu' recente
    @Test
    void testDiUtenteTutti() {
        List<PrestitoDto> tutti = service.diUtente(1, false);

        assertEquals(34, tutti.size());
        for (int i = 0; i < tutti.size() - 1; i++) {
            LocalDate questa = tutti.get(i).dataPrestito();
            LocalDate seguente = tutti.get(i + 1).dataPrestito();
            assertTrue(!questa.isBefore(seguente),
                    "ordine errato alla posizione " + i + ": " + questa + " prima di " + seguente);
        }
    }

    // ------------------------------------------------------------------
    // apertura: il caso riuscito e le sei regole, nell'ordine
    // ------------------------------------------------------------------

    /*
     * Prestito riuscito: utente 1 (STUDENTE, 30 giorni), esemplare 11.
     * Le date le calcola il server.
     */
    @Test
    @Transactional
    void testApri() {
        PrestitoDto dto = service.apri(new PrestitoRichiestaDto(1, 11));
        logger.info("--- {}", dto);

        assertNotNull(dto.id());
        assertEquals(1, dto.idUtente());
        assertEquals("INV0000011", dto.codiceInventario());
        assertEquals(LocalDate.now(), dto.dataPrestito());
        assertEquals(LocalDate.now().plusDays(30), dto.dataScadenza());
        assertNull(dto.dataRestituzione());

        // l'utente ora ha tre prestiti aperti
        assertEquals(3, service.diUtente(1, true).size());
    }

    // regola 1: l'utente esiste (404)
    @Test
    @Transactional
    void testApriUtenteInesistente() {
        NonTrovatoException ex = assertThrows(NonTrovatoException.class,
                () -> service.apri(new PrestitoRichiestaDto(999999, 11)));
        assertEquals("Utente 999999 non trovato", ex.getMessage());
    }

    // regola 2: l'esemplare esiste (404)
    @Test
    @Transactional
    void testApriEsemplareInesistente() {
        NonTrovatoException ex = assertThrows(NonTrovatoException.class,
                () -> service.apri(new PrestitoRichiestaDto(1, 999999)));
        assertEquals("Esemplare 999999 non trovato", ex.getMessage());
    }

    // regola 3: l'esemplare e' BUONO (409)
    @Test
    @Transactional
    void testApriEsemplareDanneggiato() {
        ConflittoException ex = assertThrows(ConflittoException.class,
                () -> service.apri(new PrestitoRichiestaDto(1, 12)));
        logger.info("--- {}", ex.getMessage());
        assertEquals("L'esemplare INV0000012 non e' prestabile (DANNEGGIATO)", ex.getMessage());
    }

    // regola 4: l'esemplare non e' gia' in prestito (409)
    @Test
    @Transactional
    void testApriEsemplareGiaInPrestito() {
        ConflittoException ex = assertThrows(ConflittoException.class,
                () -> service.apri(new PrestitoRichiestaDto(1, 3)));
        logger.info("--- {}", ex.getMessage());
        assertEquals("L'esemplare INV0000003 e' gia' in prestito", ex.getMessage());
    }

    // regola 5: la tessera non e' scaduta (422)
    @Test
    @Transactional
    void testApriTesseraScaduta() {
        RegolaPrestitoException ex = assertThrows(RegolaPrestitoException.class,
                () -> service.apri(new PrestitoRichiestaDto(10, 11)));
        logger.info("--- {}", ex.getMessage());
        assertEquals("La tessera di Marco Vitale e' scaduta il 2020-12-06", ex.getMessage());
    }

    // regola 6: l'utente e' sotto il limite del suo tipo (422)
    @Test
    @Transactional
    void testApriLimiteRaggiunto() {
        RegolaPrestitoException ex = assertThrows(RegolaPrestitoException.class,
                () -> service.apri(new PrestitoRichiestaDto(123, 11)));
        logger.info("--- {}", ex.getMessage());
        assertEquals("Elena Conte ha gia' 3 prestiti aperti (limite ESTERNO: 3)", ex.getMessage());
    }

    // ------------------------------------------------------------------
    // restituzione
    // ------------------------------------------------------------------

    // prestito aperto: data di restituzione = oggi
    @Test
    @Transactional
    void testRestituisci() {
        PrestitoDto dto = service.restituisci(117680);

        assertEquals(LocalDate.now(), dto.dataRestituzione());
        assertEquals(1, service.diUtente(1, true).size()); // ne resta uno aperto
    }

    // prestito gia' restituito: 409
    @Test
    @Transactional
    void testRestituisciGiaRestituito() {
        ConflittoException ex = assertThrows(ConflittoException.class,
                () -> service.restituisci(5081));
        assertEquals("Il prestito 5081 e' gia' stato restituito il 2023-12-18", ex.getMessage());
    }

    // ------------------------------------------------------------------
    // scaduti
    // ------------------------------------------------------------------

    /*
     * Prestiti scaduti: il numero dipende dal giorno in cui si esegue il
     * test, quindi si controllano le PROPRIETA' delle righe, non il
     * conteggio: aperti, con scadenza prima di oggi, dalla piu' vecchia.
     */
    @Test
    void testScaduti() {
        PaginaDto<PrestitoDto> pagina = service.scaduti(0, 20);
        logger.info("--- {} scaduti in {} pagine", pagina.totaleRighe(), pagina.totalePagine());

        assertTrue(pagina.totaleRighe() > 0);
        List<PrestitoDto> righe = pagina.contenuto();
        for (int i = 0; i < righe.size(); i++) {
            PrestitoDto p = righe.get(i);
            assertNull(p.dataRestituzione());
            assertTrue(p.dataScadenza().isBefore(LocalDate.now()));
            if (i > 0) {
                assertTrue(!p.dataScadenza().isBefore(righe.get(i - 1).dataScadenza()));
            }
        }
    }
}
