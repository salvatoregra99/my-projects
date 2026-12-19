package com.example.biblioteca.dto;

/*
 * Dati per registrare una nuova copia di una pubblicazione.
 * La collocazione (lo scaffale) e' facoltativa.
 * Il codice di inventario non si invia: lo ricava il server dall'id.
 */
public record EsemplareRichiestaDto(
        String collocazione) {
}
