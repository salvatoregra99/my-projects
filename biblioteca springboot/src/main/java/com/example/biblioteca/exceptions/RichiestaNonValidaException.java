package com.example.biblioteca.exceptions;

/*
 * Lanciata dal service quando un dato della richiesta non e' accettabile e
 * il controllo dipende dal database, quindi non si puo' scrivere come
 * annotazione sul DTO (tipo di utente che non esiste in TIPI_UTENTE, ...).
 * GestoreErrori la traduce in una risposta 400 con un ErroreDto.
 * RuntimeException: non va dichiarata nei throws.
 */
public class RichiestaNonValidaException extends RuntimeException {

    public RichiestaNonValidaException(String messaggio) {
        super(messaggio);
    }
}
