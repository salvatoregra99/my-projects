package com.salvatore.tracker_spese.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.salvatore.tracker_spese.entity.Categoria;

/**
 * Accesso ai dati della tabella "categoria".
 * È un'interfaccia: l'implementazione la genera Spring Data a runtime.
 * JpaRepository<Categoria, Long> = entity gestita + tipo della chiave primaria.
 */

// ! I metodi base (save, findAll, findById, delete, existsById) arrivano già pronti da JpaRepository.

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    // Query derivata dal nome del metodo:
    // SELECT ... FROM categoria WHERE nome = ?
    Optional<Categoria> findByNome(String nome);

    // SELECT COUNT(*) > 0 ... WHERE nome = ?
    // Serve al service per la regola "nome unico", senza caricare l'entity
    boolean existsByNome(String nome);
}