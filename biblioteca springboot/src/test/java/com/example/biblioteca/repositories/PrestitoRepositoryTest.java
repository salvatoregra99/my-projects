package com.example.biblioteca.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import com.example.biblioteca.model.Prestito;

/*
 * Attesi letti con una query diretta sullo schema appena caricato.
 *
 * ATTENZIONE: le date dello schema dipendono dal giorno del caricamento.
 * Gli attesi che dipendono da una data (scaduti, data dell'ultimo
 * prestito) si verificano con le proprieta' delle righe, non con un
 * numero fisso; i conteggi senza data restano validi.
 */
@SpringBootTest
class PrestitoRepositoryTest {

    @Autowired
    PrestitoRepository repo;

    @Test
    void count() {
        assertEquals(118662, repo.count());
    }

    /*
     * Storico paginato dell'utente 1: 34 prestiti in tutto, pagine da 10.
     */
    @Test
    void storicoUtentePaginato() {
        Page<Prestito> pagina = repo.findByUtenteIdUtenteOrderByDataPrestitoDesc(1, PageRequest.of(0, 10));

        assertEquals(34, pagina.getTotalElements());
        assertEquals(4, pagina.getTotalPages());
        assertEquals(10, pagina.getContent().size());
        // ordine decrescente per data
        List<LocalDate> date = pagina.getContent().stream().map(Prestito::getDataPrestito).toList();
        for (int i = 1; i < date.size(); i++) {
            assertTrue(!date.get(i).isAfter(date.get(i - 1)));
        }
    }

    /*
     * Esemplare 3 (INV0000003): ha un prestito aperto, all'utente 971.
     * La colonna generata ESEMPLARE_APERTO vale l'id dell'esemplare.
     */
    @Test
    void prestitoApertoDiUnEsemplare() {
        Prestito p = repo.findByEsemplareIdEsemplareAndDataRestituzioneIsNull(3).orElseThrow();

        assertNull(p.getDataRestituzione());
        assertEquals(3, p.getEsemplareAperto());
    }

    // utente 1: 2 prestiti aperti; utente 971: 1
    @Test
    void prestitiApertiDiUnUtente() {
        assertEquals(2, repo.countByUtenteIdUtenteAndDataRestituzioneIsNull(1));
        assertEquals(1, repo.countByUtenteIdUtenteAndDataRestituzioneIsNull(971));
    }

    /*
     * Prestiti aperti scaduti prima di oggi. Il numero dipende dal giorno
     * del caricamento e da quello dell'esecuzione (1214 alla data del
     * 2026-11-19 prima della ricarica del 2026-11-30, 1248 a oggi il
     * 2026-12-02): si controllano le proprieta' delle righe, non il conteggio.
     */
    @Test
    void scadutiAllaData() {
        LocalDate oggi = LocalDate.now();
        List<Prestito> scaduti = repo.findByDataRestituzioneIsNullAndDataScadenzaBefore(oggi);

        assertTrue(scaduti.size() > 0);
        for (Prestito p : scaduti) {
            assertNull(p.getDataRestituzione());
            assertTrue(p.getDataScadenza().isBefore(oggi));
        }
    }

}
