package com.example.biblioteca.services;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/*
 * Costruzione della richiesta di pagina per le ricerche paginate
 * (CONTRATTO-API.md par. 1.1): catalogo e prestiti scaduti.
 *
 * PageRequest.of(page, size, ...) lancia IllegalArgumentException se page
 * e' negativo o size e' minore di 1: senza correzione, "?size=0" darebbe
 * un 500. Il contratto non prevede errori per questi indirizzi, quindi un
 * valore non valido si tratta come un valore mancante:
 *   page < 0  -> 0   (la prima pagina)
 *   size < 1  -> 20  (la dimensione di default)
 *
 * Classe con soli metodi static: non e' un bean di Spring, si usa
 * direttamente (Paginazione.richiesta(...)).
 */
public final class Paginazione {

    // righe per pagina quando size manca o non e' valido (contratto, par. 1.1)
    public static final int DIMENSIONE_DEFAULT = 20;

    // nessuna istanza: solo metodi static
    private Paginazione() {
    }

    /*
     * Richiesta di pagina con i valori corretti e l'ordinamento indicato.
     * Per un metodo del repository che ha gia' l'ordine nel nome
     * (...OrderByDataScadenza) si passa Sort.unsorted().
     */
    public static Pageable richiesta(int page, int size, Sort ordine) {
        if (page < 0) {
            page = 0;
        }
        if (size < 1) {
            size = DIMENSIONE_DEFAULT;
        }
        return PageRequest.of(page, size, ordine);
    }
}
