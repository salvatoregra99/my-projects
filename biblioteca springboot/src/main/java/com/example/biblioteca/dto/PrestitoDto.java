package com.example.biblioteca.dto;

import java.time.LocalDate;

/*
 * Un prestito, "appiattito": accanto agli id ci sono i dati che il
 * client mostra, cosi' non servono altre chiamate.
 *   utente            "Nome Cognome"
 *   dataRestituzione  null se il prestito e' ancora aperto
 */
public record PrestitoDto(
        Integer id,
        Integer idUtente,
        String utente,
        Integer idEsemplare,
        String codiceInventario,
        String titolo,
        LocalDate dataPrestito,
        LocalDate dataScadenza,
        LocalDate dataRestituzione) {
}
