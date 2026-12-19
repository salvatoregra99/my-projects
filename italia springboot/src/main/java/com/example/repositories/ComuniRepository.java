package com.example.repositories;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import com.example.model.Comune;

public interface ComuniRepository extends CrudRepository<Comune, Integer> {

    /*
     * Query derivata dal nome del metodo:
     *   select c from Comune c where c.idProvincia = ?1 order by c.nome
     * I comuni sono circa 7.900: si leggono sempre per provincia, mai tutti.
     */
    List<Comune> findByIdProvinciaOrderByNome(Integer idProvincia);

    /*
     * Stessa forma, per regione:
     *   select c from Comune c where c.idRegione = ?1 order by c.nome
     * Il Piemonte (id 1) ha 1202 comuni: e' gia' un elenco consistente.
     */
    List<Comune> findByIdRegioneOrderByNome(Integer idRegione);

}
