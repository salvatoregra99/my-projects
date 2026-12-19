package com.example.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.model.Regione;

@SpringBootTest
public class RegioniRepositoryTest {
    private static final Logger logger = LoggerFactory.getLogger(RegioniRepositoryTest.class);

    @Autowired
    RegioniRepository repo; // inject automatica di una risorsa DI/IC

    // esercizio scrivere findById
    @Test
    void findById() {
        Integer id = 3;
        Optional<Regione> regione = repo.findById(id);

        assertTrue(regione.isPresent(), "Regione con id " + id + " non trovata");

        Regione risultatoRegione = regione.get();
        logger.info("*** {}", risultatoRegione);
        assertEquals(id, risultatoRegione.getId());
    }

    @Test
    void findAllTest() {
        Iterable<Regione> regioni = repo.findAll();
        long conta = repo.count();
        for (Regione r : regioni) {
            logger.info("*** {}", r);
        }
        assertTrue(conta == 20);
    }
}
