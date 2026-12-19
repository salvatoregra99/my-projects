package com.example.biblioteca.dto;

import java.util.List;

/*
 * Il dettaglio di una pubblicazione, con tutte le sue copie.
 *   opera      titolo uniforme dell'opera di cui e' edizione
 *   editore    nome dell'editore
 *   esemplari  tutte le copie, anche quelle non prestabili
 */
public record PubblicazioneDto(
        Integer id,
        String titolo,
        String isbn,
        Short anno,
        String lingua,
        Short pagine,
        String opera,
        String editore,
        List<EsemplareDto> esemplari) {
}
