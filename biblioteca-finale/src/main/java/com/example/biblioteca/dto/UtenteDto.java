package com.example.biblioteca.dto;

import java.time.LocalDate;

/*
 * Un utente iscritto. Il tipo e' il codice: DOCENTE, STUDENTE, ESTERNO.
 */
public record UtenteDto(
        Integer id,
        String nome,
        String cognome,
        String email,
        String tipo,
        LocalDate dataIscrizione,
        LocalDate scadenzaTessera) {
}
