package com.example.biblioteca.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.example.biblioteca.model.Esemplare;

/*
 * Repository di Esemplare.
 */
public interface EsemplareRepository extends CrudRepository<Esemplare, Integer> {

    // il codice d'inventario e' unico (nessun doppione, 2026-11-24)
    Optional<Esemplare> findByCodiceInventario(String codiceInventario);

    // alternativa al getter Pubblicazione.getEsemplari(), con ordinamento
    List<Esemplare> findByPubblicazioneIdPubblicazioneOrderByCodiceInventario(Integer idPubblicazione);

}
