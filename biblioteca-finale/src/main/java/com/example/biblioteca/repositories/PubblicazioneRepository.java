package com.example.biblioteca.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.biblioteca.model.Pubblicazione;

/*
 * Repository di Pubblicazione: il catalogo.
 */
public interface PubblicazioneRepository extends CrudRepository<Pubblicazione, Integer> {

    /*
     * ISBN: nullable ma senza doppioni (verificato il 2026-11-24), quindi
     * al piu' un risultato: Optional.
     */
    Optional<Pubblicazione> findByIsbn(String isbn);

    /*
     * Proprieta' annidata: "OperaIdOpera" e' opera.idOpera. Spring Data attraversa la
     * @ManyToOne e confronta la colonna ID_OPERA, senza join.
     */
    List<Pubblicazione> findByOperaIdOperaOrderByAnnoPubblicazione(Integer idOpera);

    /*
     * Dettaglio di una pubblicazione con esemplari, opera ed editore gia'
     * caricati: serve al service per comporre il DTO completo con
     * open-in-view=false.
     * "ConDettaglio" fra find e By e' testo libero: Spring Data lo ignora.
     */
    @EntityGraph(attributePaths = { "esemplari", "opera", "editore" })
    Optional<Pubblicazione> findConDettaglioByIdPubblicazione(Integer id);

    /*
     * Ricerca a catalogo con quattro filtri facoltativi (CONTRATTO-API.md
     * par. 3.1). Un filtro vale solo se il parametro non e' null:
     *   (:anno is null or p.annoPubblicazione = :anno)
     * Con un metodo derivato servirebbe un metodo per ogni combinazione
     * di filtri (16): una sola @Query e' piu' semplice.
     *
     * Pageable: Spring Data aggiunge da se' ordinamento e LIMIT/OFFSET, e
     * ricava dalla query anche la "select count(...)" per il totale.
     * @EntityGraph carica l'editore nella stessa SELECT: il service ne usa
     * il nome per ogni riga, senza una query in piu' per riga.
     */
    @EntityGraph(attributePaths = "editore")
    @Query("""
            select p from Pubblicazione p
            where (:titolo is null or upper(p.titolo) like upper(concat('%', :titolo, '%')))
              and (:editore is null or upper(p.editore.nome) like upper(concat('%', :editore, '%')))
              and (:anno is null or p.annoPubblicazione = :anno)
              and (:lingua is null or p.lingua = :lingua)
            """)
    Page<Pubblicazione> cerca(
            @Param("titolo") String titolo,
            @Param("editore") String editore,
            @Param("anno") Short anno,
            @Param("lingua") String lingua,
            Pageable pagina);

}
