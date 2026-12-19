package com.example.biblioteca.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.biblioteca.dto.EsemplareDto;
import com.example.biblioteca.dto.PaginaDto;
import com.example.biblioteca.dto.PubblicazioneDto;
import com.example.biblioteca.dto.PubblicazioneSinteticaDto;
import com.example.biblioteca.exceptions.NonTrovatoException;
import com.example.biblioteca.model.StatoConservazione;

/*
 * Test di PubblicazioniService: dettaglio e ricerca a catalogo
 * (CONTRATTO-API.md par. 3.1 e 3.2).
 *
 * Solo letture: nessun @Transactional, il service deve funzionare da solo.
 * Se la conversione in DTO leggesse una relazione LAZY fuori dalla
 * transazione del service, il test fallirebbe con
 * LazyInitializationException, come la chiamata dal controller.
 *
 * Attesi letti con una SELECT il 2026-12-02, schema appena caricato:
 * 9942 pubblicazioni, tutte con lingua "Italiano".
 */
@SpringBootTest
public class PubblicazioniServiceTest {
    private final PubblicazioniService service;
    private static final Logger logger = LoggerFactory.getLogger(PubblicazioniServiceTest.class);

    public PubblicazioniServiceTest(PubblicazioniService service) {
        this.service = service;
    }

    /*
     * Pubblicazione 1: campi propri, nomi letti dalle relazioni, tre
     * esemplari. INV0000003 e' BUONO ma in prestito: non disponibile.
     */
    @Test
    void testDettaglio() {
        PubblicazioneDto p = service.dettaglio(1);
        logger.info("--- {}", p);

        assertEquals(1, p.id());
        assertEquals("Cronache del silenzio", p.titolo());
        assertNull(p.isbn()); // nullo nel database
        assertEquals((short) 1928, p.anno());
        assertEquals((short) 731, p.pagine()); // anno e pagine sono entrambi Short
        assertEquals("Cronache del silenzio", p.opera()); // relazione opera
        assertEquals("Umbra & Figli", p.editore()); // relazione editore

        List<EsemplareDto> esemplari = p.esemplari();
        assertEquals(3, esemplari.size());
        assertEquals("INV0000001", esemplari.get(0).codiceInventario());
        assertTrue(esemplari.get(0).disponibile());
        assertEquals(StatoConservazione.BUONO, esemplari.get(2).conservazione());
        assertFalse(esemplari.get(2).disponibile()); // in prestito
    }

    // pubblicazione inesistente: NonTrovatoException, cioe' 404
    @Test
    void testDettaglioInesistente() {
        NonTrovatoException ex = assertThrows(NonTrovatoException.class,
                () -> service.dettaglio(999999));

        logger.info("--- {}", ex.getMessage());
        assertEquals("Pubblicazione 999999 non trovata", ex.getMessage());
    }

    /*
     * Due filtri insieme, titolo (contiene, maiuscole indifferenti) e anno:
     * tre righe, in ordine di titolo.
     */
    @Test
    void testCercaTitoloEAnno() {
        PaginaDto<PubblicazioneSinteticaDto> pagina = service.cerca("CRONACHE", null, (short) 1928, null, 0, 20);
        logger.info("--- {}", pagina);

        assertEquals(3, pagina.totaleRighe());
        assertEquals(1, pagina.totalePagine());
        assertEquals(0, pagina.pagina());
        assertEquals(20, pagina.dimensione()); // la dimensione richiesta, non le righe

        List<PubblicazioneSinteticaDto> righe = pagina.contenuto();
        assertEquals(1, righe.get(0).id());
        assertEquals("Cronache del silenzio", righe.get(0).titolo());
        assertEquals("Umbra & Figli", righe.get(0).editore());
        assertEquals(11, righe.get(1).id());
        assertEquals(234, righe.get(2).id());
    }

    // nessun filtro: l'intero catalogo, 9942 righe in 498 pagine da 20
    @Test
    void testCercaSenzaFiltri() {
        PaginaDto<PubblicazioneSinteticaDto> pagina = service.cerca(null, null, null, null, 0, 20);

        assertEquals(9942, pagina.totaleRighe());
        assertEquals(498, pagina.totalePagine());
        assertEquals(20, pagina.contenuto().size());
    }

    /*
     * Un filtro vuoto o di soli spazi vale come assente (vuotoANull).
     * Senza quella conversione "lingua = ''" escluderebbe tutte le righe.
     */
    @Test
    void testCercaFiltroVuoto() {
        PaginaDto<PubblicazioneSinteticaDto> pagina = service.cerca(" ", "", null, "", 0, 20);

        assertEquals(9942, pagina.totaleRighe());
    }

    // lingua: confronto di uguaglianza, le maiuscole contano
    @Test
    void testCercaLingua() {
        assertEquals(9942, service.cerca(null, null, null, "Italiano", 0, 1).totaleRighe());
        assertEquals(0, service.cerca(null, null, null, "italiano", 0, 1).totaleRighe());
    }

    /*
     * page e size non validi: corretti in Paginazione.richiesta (prima
     * pagina, 20 righe) invece di un 500 da PageRequest.of.
     */
    @Test
    void testCercaPaginaNonValida() {
        PaginaDto<PubblicazioneSinteticaDto> pagina = service.cerca(null, null, null, null, -1, 0);

        assertEquals(0, pagina.pagina());
        assertEquals(Paginazione.DIMENSIONE_DEFAULT, pagina.dimensione());
        assertEquals(Paginazione.DIMENSIONE_DEFAULT, pagina.contenuto().size());
    }
}
