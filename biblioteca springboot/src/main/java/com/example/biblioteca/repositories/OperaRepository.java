package com.example.biblioteca.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.biblioteca.model.Opera;

/*
 * Repository di Opera. Mostra tre modi di leggere le opere con le loro
 * pubblicazioni, con un numero di query molto diverso:
 *
 *   findAll()                    1 query per le opere; poi, per ogni
 *                                getPubblicazioni(), una query in piu'
 *                                (N+1: 8001 query con 8000 opere)
 *   findAllConPubblicazioni()    1 query sola, con left join fetch
 *   findByTitoloUniforme...      1 query sola, con @EntityGraph
 */
public interface OperaRepository extends CrudRepository<Opera, Integer> {

    /*
     * Fetch join in JPQL: opere e pubblicazioni nella stessa SELECT.
     * - "left": altrimenti le opere senza pubblicazioni sparirebbero;
     * - "distinct": la join ripete l'opera per ogni sua pubblicazione.
     *   Da Hibernate 6 il doppione in memoria e' tolto comunque; distinct
     *   resta come dichiarazione d'intenti, e per chi legge.
     * Non va combinato con un Pageable: Hibernate paginerebbe in memoria.
     */
    @Query("select distinct o from Opera o left join fetch o.pubblicazioni")
    List<Opera> findAllConPubblicazioni();

    /*
     * Stesso effetto senza scrivere JPQL: la query e' derivata dal nome,
     * @EntityGraph aggiunge il caricamento della collezione.
     */
    @EntityGraph(attributePaths = "pubblicazioni")
    List<Opera> findByTitoloUniformeContainingIgnoreCase(String parte);

}
