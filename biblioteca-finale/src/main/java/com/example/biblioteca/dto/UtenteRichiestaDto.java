package com.example.biblioteca.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/*
 * Dati per iscrivere un utente (POST) o modificarlo (PUT).
 * Le date non si inviano: le calcola il server.
 * Sul tipo solo @NotBlank: che il codice esista lo controlla il service
 * sulla tabella TIPI_UTENTE (RichiestaNonValidaException, 400). Un elenco
 * scritto qui, @Pattern(regexp = "DOCENTE|STUDENTE|ESTERNO"), ripeterebbe
 * i dati della tabella e andrebbe riscritto a ogni tipo nuovo.
 */
public record UtenteRichiestaDto(
        @NotBlank(message = "Il nome è obbligatorio") String nome,
        @NotBlank(message = "Il cognome è obbligatorio") String cognome,
        @NotBlank(message = "L'email è obbligatoria")
        @Email(message = "L'email non è valida") String email,
        @NotBlank(message = "Il tipo di utente è obbligatorio") String tipo) {
}
