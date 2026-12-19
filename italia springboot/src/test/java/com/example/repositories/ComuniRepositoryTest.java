package com.example.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.model.Comune;
import com.example.model.Regione;

/*
 * Test del repository dei comuni, sul server del corso (HSQLDB sulla 9001).
 * Attesi letti dal database il 2026-11-20 (provincia 1 = Torino):
 * 315 comuni, il primo in ordine di nome e' Agliè, l'ultimo Volvera.
 */
@SpringBootTest
public class ComuniRepositoryTest {
    private static final Logger logger = LoggerFactory.getLogger(ComuniRepositoryTest.class);

    // iniezione per costruttore: funziona nei test grazie a
    // spring.test.constructor.autowire.mode=all in junit-platform.properties
    private final ComuniRepository repo;

    public ComuniRepositoryTest(ComuniRepository repo) {
        this.repo = repo;
    }

    /* un comune noto, per chiave: Torino */
    @Test
    void findById() {
        Optional<Comune> comune = repo.findById(1272);

        assertTrue(comune.isPresent(), "Comune con id 1272 non trovato");
        logger.info("*** {}", comune.get());
        assertEquals("Torino", comune.get().getNome());
        assertEquals("L219", comune.get().getCodiceCatastale());
        assertEquals(1, comune.get().getIdProvincia());
    }

    /* la query derivata: quanti, quali, e in che ordine */
    @Test
    void findByIdProvinciaOrderByNome() {
        List<Comune> comuni = repo.findByIdProvinciaOrderByNome(1);

        assertEquals(315, comuni.size());
        assertEquals("Agliè", comuni.get(0).getNome());
        assertEquals("Volvera", comuni.get(comuni.size() - 1).getNome());
        // ogni comune restituito appartiene davvero alla provincia chiesta
        comuni.forEach(c -> assertEquals(1, c.getIdProvincia()));
    }

    /* una provincia che non esiste: lista vuota, non null e nessuna eccezione */
    @Test
    void findByIdProvinciaInesistente() {
        List<Comune> comuni = repo.findByIdProvinciaOrderByNome(99999);

        assertTrue(comuni.isEmpty());
    }

    @Test
    void testFindByIdRegioneOrderByNome() {
        List<Comune> comuni = repo.findByIdRegioneOrderByNome( 2);
        assertEquals(74, comuni.size());
        assertEquals("Allein", comuni.get(0).getNome());
        assertEquals("Villeneuve", comuni.get(comuni.size() - 1).getNome());
        comuni.forEach(c -> assertEquals(2, c.getIdRegione()));
    
    }
}
