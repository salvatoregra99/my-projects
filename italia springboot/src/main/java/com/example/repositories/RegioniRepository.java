package com.example.repositories;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.example.model.Regione;

@Repository
public interface RegioniRepository extends CrudRepository<Regione, Integer> {

    /*
     * Tutte le regioni in ordine di nome (query derivata):
     *   select r from Regione r order by r.nome
     */
    List<Regione> findAllByOrderByNome();

}

