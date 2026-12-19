package com.example.biblioteca.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;

import com.example.biblioteca.model.Prestito;

/*
 * Le due @Query in JPQL di PrestitoRepository:
 *   prestitiDiUtente, prestitiApertiDiUtente.
 *
 * I primi due test le confrontano con i metodi derivati equivalenti:
 * stesse righe, stesso ordine. Il confronto non dipende dai conteggi del
 * database, che cambiano con le prove che scrivono: i due metodi leggono
 * le stesse righe, qualunque esse siano. L'ordine e' confrontabile perche'
 * l'utente 1 non ha due prestiti nella stessa data (verificato il
 * 2026-11-27 con GROUP BY DATA_PRESTITO HAVING COUNT(*) > 1: nessuna riga).
 *
 * Gli altri test mostrano che cosa carica "join fetch" e che cosa resta
 * LAZY. Volutamente SENZA @Transactional: ogni chiamata al repository apre
 * e chiude la sua transazione, quindi dopo la chiamata la sessione di
 * Hibernate e' chiusa, come nel controller con open-in-view=false.
 */
@SpringBootTest
class PrestitoRepositoryJpqlTest {

    @Autowired
    PrestitoRepository repo;

    // tutti i prestiti dell'utente 1: JPQL e metodo derivato coincidono
    @Test
    void prestitiDiUtenteComeIlMetodoDerivato() {
        List<Integer> jpql = ids(repo.prestitiDiUtente(1));
        List<Integer> derivato = ids(repo.findByUtenteIdUtenteOrderByDataPrestitoDesc(1));

        assertFalse(jpql.isEmpty());
        assertEquals(derivato, jpql);
    }

    // solo gli aperti: coincidono, e nessuno ha la data di restituzione
    @Test
    void prestitiApertiDiUtenteComeIlMetodoDerivato() {
        List<Prestito> aperti = repo.prestitiApertiDiUtente(1);
        List<Integer> derivato = ids(repo.findByUtenteIdUtenteAndDataRestituzioneIsNullOrderByDataPrestitoDesc(1));

        assertFalse(aperti.isEmpty());
        assertEquals(derivato, ids(aperti));
        for (Prestito p : aperti) {
            assertNull(p.getDataRestituzione());
        }
    }

    // utente inesistente: lista vuota, nessuna eccezione (da qui existsById nel service)
    @Test
    void utenteInesistenteListaVuota() {
        assertTrue(repo.prestitiDiUtente(999999).isEmpty());
    }

    /*
     * Con join fetch utente, esemplare e pubblicazione arrivano gia'
     * caricati: si leggono anche a sessione chiusa, senza
     * LazyInitializationException e senza altre query.
     */
    @Test
    void joinFetchCaricaLeRelazioni() {
        Prestito p = repo.prestitiDiUtente(1).get(0);

        assertTrue(Hibernate.isInitialized(p.getUtente()));
        assertTrue(Hibernate.isInitialized(p.getEsemplare()));
        assertTrue(Hibernate.isInitialized(p.getEsemplare().getPubblicazione()));
        // lettura a sessione chiusa: funziona solo perche' e' gia' caricato
        assertNotNull(p.getEsemplare().getPubblicazione().getTitolo());
    }

    /*
     * Per contrasto: il metodo paginato non ha ne' join fetch ne'
     * @EntityGraph, e l'esemplare resta un proxy LAZY non inizializzato.
     * L'id del proxy si legge comunque: Hibernate lo conosce dalla chiave
     * esterna (PRESTITI.ID_ESEMPLARE) e non ha bisogno della sessione.
     */
    @Test
    void senzaJoinFetchRestaUnProxy() {
        Prestito p = repo.findByUtenteIdUtenteOrderByDataPrestitoDesc(1, PageRequest.of(0, 1))
                .getContent().get(0);

        assertFalse(Hibernate.isInitialized(p.getEsemplare()));
        assertNotNull(p.getEsemplare().getIdEsemplare());
        // leggere l'id non ha inizializzato il proxy
        assertFalse(Hibernate.isInitialized(p.getEsemplare()));
    }

    // gli id dei prestiti, nell'ordine della lista
    private List<Integer> ids(List<Prestito> prestiti) {
        return prestiti.stream().map(Prestito::getIdPrestito).toList();
    }
}
