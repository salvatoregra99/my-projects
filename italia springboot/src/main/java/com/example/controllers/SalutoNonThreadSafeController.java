package com.example.controllers;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/*
 * DEMO DI UN ERRORE: controller che NON e' thread-safe.
 *
 * Il controller e' un bean singleton: Spring ne crea UNA sola istanza e il
 * DispatcherServlet la invoca da piu' thread in parallelo, uno per
 * richiesta. Il campo "nome" qui sotto e' quindi condiviso fra tutte le
 * richieste in corso nello stesso momento. E' lo stesso errore della
 * servlet SalutoNonThreadSafeServlet di demo-servlet: Spring non aggiunge
 * alcuna sincronizzazione.
 *
 * Prova (due schede del browser, entro i 5 secondi di attesa):
 *   scheda 1:  http://localhost:8080/saluto?nome=Anna
 *   scheda 2:  http://localhost:8080/saluto?nome=Bruno
 * La scheda 1 risponde "Ciao Bruno".
 *
 * Stessa prova da terminale:
 *   curl "http://localhost:8080/saluto?nome=Anna" &
 *   sleep 1
 *   curl "http://localhost:8080/saluto?nome=Bruno"
 *   wait
 *
 * Correzione: "nome" resta il parametro del metodo (o una variabile
 * locale) e il campo sparisce. Nei campi di un componente singleton solo
 * dipendenze final iniettate per costruttore (a loro volta senza stato)
 * e costanti.
 */
@RestController
public class SalutoNonThreadSafeController {

    // ERRORE VOLUTO: stato della singola richiesta in un campo d'istanza
    // di un bean singleton, condiviso da tutti i thread
    private String nome;

    // Attesa che allarga la finestra della corsa critica, per poterla mostrare
    private static final long ATTESA_MS = 5000;

    /*
     * GET /saluto?nome=...: risposta in testo semplice.
     * Il parametro arriva gia' come argomento del metodo, ma per la demo
     * viene copiato nel campo condiviso e riletto dopo l'attesa.
     */
    @GetMapping(path = "/saluto", produces = MediaType.TEXT_PLAIN_VALUE)
    public String saluta(@RequestParam("nome") String nomeRicevuto) {

        // 1. Scrittura del campo condiviso
        nome = nomeRicevuto;

        // 2. Lavoro simulato: intanto un'altra richiesta puo' riscrivere "nome"
        try {
            Thread.sleep(ATTESA_MS);
        } catch (InterruptedException e) {
            // si ripristina lo stato di interruzione e si prosegue
            Thread.currentThread().interrupt();
        }

        // 3. Lettura del campo: non e' detto che valga ancora quanto scritto al passo 1
        return "Ciao " + nome + "\n"
                + "\n"
                + "parametro ricevuto: " + nomeRicevuto + "\n"
                // Prova che l'istanza e' una sola e i thread sono diversi
                + "istanza controller: " + Integer.toHexString(System.identityHashCode(this)) + "\n"
                + "thread:             " + Thread.currentThread().getName() + "\n";
    }
}
