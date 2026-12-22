package com.salvatore.tracker_spese.exception;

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