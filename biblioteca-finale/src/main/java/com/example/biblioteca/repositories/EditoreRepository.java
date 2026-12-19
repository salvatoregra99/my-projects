package com.example.biblioteca.repositories;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import com.example.biblioteca.model.Editore;

/*
 * Repository di Editore.
 */
public interface EditoreRepository extends CrudRepository<Editore, Integer> {

    /*
     * Ricerca per parte del nome, senza distinzione di maiuscole:
     *   select e from Editore e
     *   where upper(e.nome) like upper('%' || ?1 || '%')
     *   order by e.nome
     */
    List<Editore> findByNomeContainingIgnoreCaseOrderByNome(String parte);

}
