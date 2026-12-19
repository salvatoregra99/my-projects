package com.example.biblioteca.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.example.biblioteca.model.Utente;

/*
 * Attesi letti con una query diretta il 2026-11-24.
 */
@SpringBootTest
class UtenteRepositoryTest {

    @Autowired
    UtenteRepository repo;

    @Test
    void count() {
        assertEquals(3000, repo.count());
    }

    /*
     * Utente 1, tipo STUDENTE. Il test e' @Transactional perche' legge la
     * @ManyToOne LAZY verso TipoUtente oltre l'id.
     */
    @Test
    @Transactional
    void findByEmail() {
        Utente u = repo.findByEmail("laura.moretti1@example.org").orElseThrow();

        assertEquals(1, u.getIdUtente());
        assertEquals("STUDENTE", u.getTipo().getCodiceTipo());
        assertEquals(5, u.getTipo().getMaxPrestiti().intValue());
    }

    @Test
    void findByEmailInesistente() {
        assertTrue(repo.findByEmail("nessuno@example.org").isEmpty());
    }

}
