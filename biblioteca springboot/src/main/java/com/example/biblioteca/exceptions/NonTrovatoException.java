package com.example.biblioteca.exceptions;

/*
 * Lanciata dal service quando l'oggetto cercato non esiste (utente, esemplare, ...).
 * GestoreErrori la traduce in una risposta 404 con un ErroreDto.
 * RuntimeException: non va dichiarata nei throws.
 */
public class NonTrovatoException extends RuntimeException {

    public NonTrovatoException(String messaggio) {
        super(messaggio);
    }
}
