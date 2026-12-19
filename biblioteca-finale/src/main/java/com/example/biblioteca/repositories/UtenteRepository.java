package com.example.biblioteca.repositories;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.example.biblioteca.model.Utente;

/*
 * Repository di Utente.
 */
public interface UtenteRepository extends CrudRepository<Utente, Integer> {

    // l'email non ha doppioni (2026-11-24): al piu' un utente
    Optional<Utente> findByEmail(String email);

}
