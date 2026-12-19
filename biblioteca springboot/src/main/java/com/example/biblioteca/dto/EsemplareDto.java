package com.example.biblioteca.dto;

import com.example.biblioteca.model.StatoConservazione;

/*
 * Una copia fisica.
 *   disponibile  true se si puo' prestare adesso:
 *                conservazione BUONO e nessun prestito aperto
 */
public record EsemplareDto(
        Integer id,
        String codiceInventario,
        String collocazione,
        StatoConservazione conservazione,
        boolean disponibile) {
}
