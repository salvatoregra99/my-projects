package com.example.biblioteca.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.biblioteca.model.Editore;

/*
 * Attesi letti con una query diretta il 2026-11-24.
 */
@SpringBootTest
class EditoreRepositoryTest {

    @Autowired
    EditoreRepository repo;

    @Test
    void count() {
        assertEquals(150, repo.count());
    }

    @Test
    void findById() {
        assertEquals("Aldina Editore", repo.findById(1).orElseThrow().getNome());
    }

    /*
     * "cardo" in minuscolo trova i sei editori Cardo:
     * Cardo & Figli, Cardo Editore, Cardo Editrice, Cardo Edizioni,
     * Cardo Libri, Cardo Press. L'ordine alfabetico e' quello del database.
     */
    @Test
    void findByNomeContainingIgnoreCase() {
        List<Editore> editori = repo.findByNomeContainingIgnoreCaseOrderByNome("cardo");

        assertEquals(6, editori.size());
        editori.forEach(e -> assertTrue(e.getNome().startsWith("Cardo")));
    }

}
