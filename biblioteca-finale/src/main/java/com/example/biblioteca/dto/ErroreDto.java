package com.example.biblioteca.dto;

/*
 * Il corpo di ogni risposta di errore.
 *   stato      il codice HTTP (400, 404, 409, 422)
 *   messaggio  testo leggibile, mostrato dal client all'utente
 */
public record ErroreDto(int stato, String messaggio) {
}
