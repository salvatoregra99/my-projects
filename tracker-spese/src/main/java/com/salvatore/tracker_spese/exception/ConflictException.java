package com.salvatore.tracker_spese.exception;

// ! ConflictException — la richiesta viola una regola (es. nome categoria già esistente). Diventa HTTP 409

/**
 * Lanciata quando la richiesta viola una regola di business
 * (es. nome categoria già esistente, categoria con spese associate).
 * Verrà tradotta in una risposta HTTP 409 dal GlobalExceptionHandler.
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}