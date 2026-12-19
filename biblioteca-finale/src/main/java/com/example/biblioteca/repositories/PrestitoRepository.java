package com.example.biblioteca.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.biblioteca.model.Prestito;

/*
 * Repository di Prestito. Sostituisce le collezioni che NON sono mappate
 * (Utente -> prestiti, Esemplare -> prestiti): le liste si chiedono qui,
 * con una query e, dove servono, una pagina.
 *
 * Prestito aperto = dataRestituzione IS NULL.
 */
public interface PrestitoRepository extends CrudRepository<Prestito, Integer> {

    /*
     * Storico dei prestiti di un utente, dal piu' recente, a pagine.
     * Uso: findByUtenteIdUtenteOrderByDataPrestitoDesc(1, PageRequest.of(0, 10))
     * Page porta anche il totale (getTotalElements): Spring Data lancia una
     * seconda query, di conteggio.
     */
    Page<Prestito> findByUtenteIdUtenteOrderByDataPrestitoDesc(Integer idUtente, Pageable pagina);

    /*
     * Il prestito aperto di un esemplare, se c'e'. Al piu' uno: lo garantisce
     * il vincolo UQ_PRESTITI_APERTI. Il service lo usa per dire "esemplare
     * gia' in prestito" prima di tentare l'INSERT.
     */
    Optional<Prestito> findByEsemplareIdEsemplareAndDataRestituzioneIsNull(Integer idEsemplare);

    /*
     * Quanti prestiti aperti ha un utente: da confrontare con
     * TipoUtente.maxPrestiti (regola 6 dell'apertura, CONTRATTO-API.md par. 3.6).
     */
    long countByUtenteIdUtenteAndDataRestituzioneIsNull(Integer idUtente);

    /*
     * Prestiti aperti con la scadenza superata alla data indicata.
     * Si passa la data, non si usa CURRENT_DATE nella query: il metodo resta
     * provabile con un risultato fisso.
     */
    List<Prestito> findByDataRestituzioneIsNullAndDataScadenzaBefore(LocalDate data);

    /*
     * --- Metodi per il service dei prestiti (CONTRATTO-API.md) ---
     *
     * @EntityGraph: ogni PrestitoDto mostra nome dell'utente, codice
     * dell'esemplare e titolo della pubblicazione. Senza il grafo ogni riga
     * farebbe fino a tre query in piu' (N+1); con il grafo utente,
     * esemplare e pubblicazione arrivano nella stessa SELECT.
     */

    // tutti i prestiti di un utente, dal piu' recente (lista semplice)
    @EntityGraph(attributePaths = { "utente", "esemplare", "esemplare.pubblicazione" })
    List<Prestito> findByUtenteIdUtenteOrderByDataPrestitoDesc(Integer idUtente);

    // solo i prestiti ancora aperti di un utente
    @EntityGraph(attributePaths = { "utente", "esemplare", "esemplare.pubblicazione" })
    List<Prestito> findByUtenteIdUtenteAndDataRestituzioneIsNullOrderByDataPrestitoDesc(Integer idUtente);

    // prestiti scaduti, dalla scadenza piu' vecchia, a pagine
    @EntityGraph(attributePaths = { "utente", "esemplare", "esemplare.pubblicazione" })
    Page<Prestito> findByDataRestituzioneIsNullAndDataScadenzaBeforeOrderByDataScadenza(
            LocalDate data, Pageable pagina);

    // l'esemplare ha un prestito aperto? (true = non disponibile)
    boolean existsByEsemplareIdEsemplareAndDataRestituzioneIsNull(Integer idEsemplare);

    /*
     * --- Le stesse due liste dell'utente, scritte in JPQL ---
     *
     * Equivalenti ai metodi derivati con @EntityGraph qui sopra:
     *   prestitiDiUtente        = findByUtenteIdUtenteOrderByDataPrestitoDesc
     *   prestitiApertiDiUtente  = findByUtenteIdUtenteAndDataRestituzioneIsNullOrderByDataPrestitoDesc
     * Con @Query il nome del metodo e' libero: Spring Data non lo interpreta.
     *
     * Nella query si usano i nomi Java (entity Prestito, campi utente,
     * dataPrestito, ...), non quelli delle tabelle; le parole chiave
     * (select, where, order by) non distinguono maiuscole e minuscole.
     *
     * "join fetch": carica utente, esemplare e pubblicazione dell'esemplare
     * nella stessa SELECT, come fa @EntityGraph. Senza, ogni riga farebbe
     * fino a due query in piu' per esemplare e pubblicazione (N+1).
     *
     * p.utente.idUtente: confronta la colonna PRESTITI.ID_UTENTE; il join
     * verso UTENTI c'e' solo per il "join fetch".
     *
     * @Param("idUtente") lega il parametro Java al segnaposto :idUtente, a
     * prescindere da come il compilatore conserva i nomi dei parametri.
     */

    // tutti i prestiti di un utente, dal piu' recente
    @Query("""
            select p from Prestito p
              join fetch p.utente
              join fetch p.esemplare e
              join fetch e.pubblicazione
             where p.utente.idUtente = :idUtente
             order by p.dataPrestito desc
            """)
    List<Prestito> prestitiDiUtente(@Param("idUtente") Integer idUtente);

    // solo i prestiti ancora aperti (dataRestituzione IS NULL), dal piu' recente
    @Query("""
            select p from Prestito p
              join fetch p.utente
              join fetch p.esemplare e
              join fetch e.pubblicazione
             where p.utente.idUtente = :idUtente
               and p.dataRestituzione is null
             order by p.dataPrestito desc
            """)
    List<Prestito> prestitiApertiDiUtente(@Param("idUtente") Integer idUtente);

}
