package com.example.repositories;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import com.example.model.Provincia;

@Repository
public interface ProvinceRepository extends CrudRepository<Provincia, Integer> {

    /*
     * Query derivata dal nome del metodo: Spring Data la traduce in
     *   select p from Provincia p where p.idRegione = ?1 order by p.nome
     * Nessuna implementazione da scrivere. Il tipo di ritorno List e' ammesso
     * anche estendendo CrudRepository.
     */
    List<Provincia> findByIdRegioneOrderByNome(Integer idRegione);

    /*
     * Tutte le province in ordine di nome:
     *   select p from Provincia p order by p.nome
     * "findAll" + "By" senza condizioni + "OrderByNome".
     */
    List<Provincia> findAllByOrderByNome();

}
