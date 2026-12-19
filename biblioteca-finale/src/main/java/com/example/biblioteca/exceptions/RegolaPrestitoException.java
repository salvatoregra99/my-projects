package com.example.biblioteca.exceptions;

/*
 * Lanciata dal service quando una regola del prestito non e' rispettata (tessera scaduta, limite raggiunto).
 * GestoreErrori la traduce in una risposta 422 con un ErroreDto.
 * RuntimeException: non va dichiarata nei throws.
 */
public class RegolaPrestitoException extends RuntimeException {

    public RegolaPrestitoException(String messaggio) {
        super(messaggio);
    }
}
