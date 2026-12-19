package com.example.biblioteca.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.biblioteca.model.TipoUtente;

/*
 * Test sul database corsodb (server HSQLDB sulla 9001, schema BIBLIOTECA).
 * Attesi letti con una query diretta il 2026-11-24.
 */
@SpringBootTest
class TipoUtenteRepositoryTest {

    @Autowired
    TipoUtenteRepository repo;

    // DOCENTE, ESTERNO, STUDENTE
    @Test
    void count() {
        assertEquals(3, repo.count());
    }

    // chiave String: findById riceve il codice, non un numero
    @Test
    void findByIdStudente() {
        Optional<TipoUtente> tipo = repo.findById("STUDENTE");

        assertTrue(tipo.isPresent());
        assertEquals(5, tipo.get().getMaxPrestiti().intValue());
        assertEquals(30, tipo.get().getGiorniPrestito().intValue());
    }

    @Test
    void findByIdInesistente() {
        assertTrue(repo.findById("PENSIONATO").isEmpty());
    }

}
