package com.salvatore.tracker_spese.exception;

// ! NotFoundException — la risorsa richiesta non esiste (es. categoria con id 99). Diventa HTTP 404.

/**
 * Lanciata quando una risorsa richiesta non esiste (es. categoria con id
 * inesistente).
 * Verrà tradotta in una risposta HTTP 404 dal GlobalExceptionHandler.
 * Estende RuntimeException: è "unchecked", quindi non obbliga a dichiarare
 * "throws".
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}