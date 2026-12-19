package com.example.biblioteca.controllers;

import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.example.biblioteca.dto.ErroreDto;
import com.example.biblioteca.exceptions.ConflittoException;
import com.example.biblioteca.exceptions.NonTrovatoException;
import com.example.biblioteca.exceptions.RegolaPrestitoException;
import com.example.biblioteca.exceptions.RichiestaNonValidaException;

/*
 * Traduce le eccezioni in risposte di errore, tutte con lo stesso corpo
 * ErroreDto (CONTRATTO-API.md par. 1.2).
 *
 * @RestControllerAdvice: vale per tutti i controller. Quando un metodo di
 * un controller (o del service che chiama) lancia un'eccezione, Spring
 * cerca qui il metodo @ExceptionHandler per quel tipo e ne usa la risposta.
 */
@RestControllerAdvice
public class GestoreErrori {

    // 404: l'oggetto cercato non esiste
    @ExceptionHandler(NonTrovatoException.class)
    public ResponseEntity<ErroreDto> nonTrovato(NonTrovatoException ex) {
        return risposta(404, ex.getMessage());
    }

    // 409: l'operazione contrasta con lo stato attuale
    @ExceptionHandler(ConflittoException.class)
    public ResponseEntity<ErroreDto> conflitto(ConflittoException ex) {
        return risposta(409, ex.getMessage());
    }

    // 400: un dato della richiesta rifiutato dal service, perche' il
    // controllo dipende dal database (es. tipo di utente inesistente)
    @ExceptionHandler(RichiestaNonValidaException.class)
    public ResponseEntity<ErroreDto> nonValida(RichiestaNonValidaException ex) {
        return risposta(400, ex.getMessage());
    }

    // 422: una regola del prestito non e' rispettata
    @ExceptionHandler(RegolaPrestitoException.class)
    public ResponseEntity<ErroreDto> regola(RegolaPrestitoException ex) {
        return risposta(422, ex.getMessage());
    }

    /*
     * 400: un DTO con @Valid non rispetta le sue annotazioni.
     * Il messaggio riunisce i testi scritti nelle annotazioni dei DTO
     * (message = "..."), separati da "; ", es.
     * "Il nome è obbligatorio; L'email non è valida".
     *
     * Con uno stream:
     *   map(FieldError::getDefaultMessage)  da ogni errore il suo testo
     *                                       (equivale a e -> e.getDefaultMessage())
     *   Collectors.joining("; ")            unisce i testi, con "; " solo FRA
     *                                       un testo e l'altro
     * Con un for servirebbe un if per non mettere "; " prima del primo testo.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroreDto> nonValido(MethodArgumentNotValidException ex) {
        String messaggio = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return risposta(400, messaggio);
    }

    /*
     * 400: il corpo manca o non e' JSON leggibile, oppure un valore non si
     * converte (es. "conservazione": "ROTTO", che non e' nell'enum).
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroreDto> illeggibile(HttpMessageNotReadableException ex) {
        return risposta(400, "Corpo della richiesta mancante o non valido");
    }

    /*
     * 409: un vincolo del database ha rifiutato l'operazione. Capita se
     * due richieste arrivano insieme e superano entrambe i controlli del
     * service (es. due prestiti dello stesso esemplare): il vincolo
     * UQ_PRESTITI_APERTI e' l'ultima difesa.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroreDto> vincolo(DataIntegrityViolationException ex) {
        return risposta(409, "Operazione rifiutata dal database: i dati sono cambiati, riprovare");
    }

    // costruisce la risposta: codice HTTP e corpo ErroreDto
    private ResponseEntity<ErroreDto> risposta(int stato, String messaggio) {
        return ResponseEntity.status(stato).body(new ErroreDto(stato, messaggio));
    }
}
