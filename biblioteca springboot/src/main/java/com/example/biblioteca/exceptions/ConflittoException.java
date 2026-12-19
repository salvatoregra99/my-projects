package com.example.biblioteca.exceptions;

/*
 * Lanciata dal service quando l'operazione contrasta con lo stato attuale (esemplare gia' in prestito, email gia' usata, ...).
 * GestoreErrori la traduce in una risposta 409 con un ErroreDto.
 * RuntimeException: non va dichiarata nei throws.
 */
public class ConflittoException extends RuntimeException {

    public ConflittoException(String messaggio) {
        super(messaggio);
    }
}
