package com.example.biblioteca.repositories;

import org.springframework.data.repository.CrudRepository;

import com.example.biblioteca.model.Sanzione;

/*
 * Repository di Sanzione (estensione del progetto, fuori dal contratto
 * dell'API). Solo i metodi ereditati: le query del caso d'uso (sanzioni non
 * pagate di un utente, totale dovuto, ...) sono da scrivere quando si
 * realizza l'estensione.
 */
public interface SanzioneRepository extends CrudRepository<Sanzione, Integer> {

}
