package com.example.biblioteca.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.biblioteca.model.Esemplare;
import com.example.biblioteca.model.StatoConservazione;

/*
 * Attesi letti con una query diretta il 2026-11-24.
 */
@SpringBootTest
class EsemplareRepositoryTest {

    @Autowired
    EsemplareRepository repo;

    @Test
    void count() {
        assertEquals(20025, repo.count());
    }

    // l'enum si legge dalla colonna VARCHAR: 'BUONO' -> StatoConservazione.BUONO
    @Test
    void findByCodiceInventario() {
        Esemplare e = repo.findByCodiceInventario("INV0000001").orElseThrow();

        assertEquals(1, e.getIdEsemplare());
        assertEquals(StatoConservazione.BUONO, e.getConservazione());
    }

    @Test
    void findByPubblicazioneIdPubblicazione() {
        assertEquals(3, repo.findByPubblicazioneIdPubblicazioneOrderByCodiceInventario(1).size());
    }

}
