package com.example.biblioteca.repositories;

import org.springframework.data.repository.CrudRepository;

import com.example.biblioteca.model.Prenotazione;

/*
 * Repository di Prenotazione (estensione del progetto, fuori dal contratto
 * dell'API). Solo i metodi ereditati: le query del caso d'uso (prenotazioni
 * attive di una pubblicazione, coda in ordine di richiesta, ...) sono da
 * scrivere quando si realizza l'estensione.
 */
public interface PrenotazioneRepository extends CrudRepository<Prenotazione, Integer> {

}
