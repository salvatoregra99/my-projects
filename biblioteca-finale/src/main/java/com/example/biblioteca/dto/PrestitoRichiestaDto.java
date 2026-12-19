package com.example.biblioteca.dto;

import jakarta.validation.constraints.NotNull;

/*
 * Richiesta di apertura di un prestito: chi prende quale copia.
 * Le date non si inviano: le calcola il server.
 */
public record PrestitoRichiestaDto(
        @NotNull(message = "L'utente è obbligatorio") Integer idUtente,
        @NotNull(message = "L'esemplare è obbligatorio") Integer idEsemplare) {
}
