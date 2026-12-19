package com.example.biblioteca.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.biblioteca.model.Esemplare;
import com.example.biblioteca.model.Pubblicazione;

/*
 * Attesi letti con una query diretta il 2026-11-24.
 * Classe non transazionale: i test verificano che i metodi con
 * @EntityGraph restituiscano relazioni gia' caricate.
 */
@SpringBootTest
class PubblicazioneRepositoryTest {

    @Autowired
    PubblicazioneRepository repo;

    @Test
    void count() {
        assertEquals(9942, repo.count());
    }

    // il primo ISBN non nullo: pubblicazione 3, «Cronache del silenzio: un percorso»
    @Test
    void findByIsbn() {
        Pubblicazione p = repo.findByIsbn("9780000314187").orElseThrow();

        assertEquals(3, p.getIdPubblicazione());
    }

    // la pubblicazione 1 non ha ISBN: findByIsbn(null) non e' il modo di cercarla
    @Test
    void findByIsbnInesistente() {
        assertTrue(repo.findByIsbn("0000000000000").isEmpty());
    }

    @Test
    void findByOperaIdOpera() {
        List<Pubblicazione> pubblicazioni = repo.findByOperaIdOperaOrderByAnnoPubblicazione(5);

        assertEquals(2, pubblicazioni.size());
    }

    /*
     * Dettaglio con @EntityGraph, fuori transazione: esemplari, opera ed
     * editore sono gia' caricati. Pubblicazione 1, «Cronache del silenzio»:
     * esemplari INV0000001, INV0000002, INV0000003; opera 1.
     */
    @Test
    void findConDettaglioByIdPubblicazione() {
        Pubblicazione p = repo.findConDettaglioByIdPubblicazione(1).orElseThrow();

        List<String> codici = p.getEsemplari().stream().map(Esemplare::getCodiceInventario).toList();
        assertEquals(List.of("INV0000001", "INV0000002", "INV0000003"), codici);
        assertEquals(1, p.getOpera().getIdOpera());
        assertTrue(p.getEditore().getNome() != null);
    }

}
