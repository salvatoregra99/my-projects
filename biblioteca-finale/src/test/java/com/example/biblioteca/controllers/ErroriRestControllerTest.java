package com.example.biblioteca.controllers;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/*
 * Test dei codici di errore attraverso HTTP: un caso per ogni metodo di
 * GestoreErrori, piu' i codici di successo che decide il controller (201).
 *
 * Perche' attraverso HTTP: il 400 di @Valid e quello del corpo illeggibile
 * li produce Spring PRIMA di chiamare il service, e la traduzione delle
 * eccezioni in codice + ErroreDto la fa GestoreErrori. Nessuna delle due
 * cose si vede chiamando il service direttamente.
 *
 * MockMvc simula le richieste senza avviare il server.
 * jsonPath("$.messaggio") legge un campo del JSON della risposta.
 * I test che possono scrivere hanno @Transactional: rollback alla fine.
 */
@SpringBootTest
@AutoConfigureMockMvc
public class ErroriRestControllerTest {
    private final MockMvc mvc;

    public ErroriRestControllerTest(MockMvc mvc) {
        this.mvc = mvc;
    }

    // 404: NonTrovatoException
    @Test
    void test404() throws Exception {
        mvc.perform(get("/api/pubblicazioni/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.stato").value(404))
                .andExpect(jsonPath("$.messaggio").value("Pubblicazione 999999 non trovata"));
    }

    // 400 da @Valid: il testo scritto nell'annotazione del DTO
    @Test
    @Transactional
    void test400Valid() throws Exception {
        mvc.perform(patch("/api/esemplari/12").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.stato").value(400))
                .andExpect(jsonPath("$.messaggio").value("Lo stato di conservazione è obbligatorio"));
    }

    /*
     * 400 da @Valid con due campi sbagliati: i testi uniti da "; "
     * (lo stream con Collectors.joining in GestoreErrori).
     * L'ordine non e' garantito: si controlla che ci siano entrambi.
     */
    @Test
    void test400DueCampi() throws Exception {
        String json = """
                {"nome": "", "cognome": "Pani",
                 "email": "non-una-email", "tipo": "STUDENTE"}
                """;
        mvc.perform(post("/api/utenti").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.messaggio").value(containsString("Il nome è obbligatorio")))
                .andExpect(jsonPath("$.messaggio").value(containsString("; ")))
                .andExpect(jsonPath("$.messaggio").value(containsString("L'email non è valida")));
    }

    // 400 dal corpo illeggibile: un valore fuori dall'enum
    @Test
    @Transactional
    void test400Enum() throws Exception {
        mvc.perform(patch("/api/esemplari/12").contentType(MediaType.APPLICATION_JSON)
                .content("{\"conservazione\": \"ROTTO\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.messaggio").value("Corpo della richiesta mancante o non valido"));
    }

    // 400 dal corpo mancante: il nuovo esemplare vuole almeno {}
    @Test
    @Transactional
    void test400CorpoMancante() throws Exception {
        mvc.perform(post("/api/pubblicazioni/5/esemplari").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.messaggio").value("Corpo della richiesta mancante o non valido"));
    }

    // 201 sul nuovo esemplare, con {} come corpo
    @Test
    @Transactional
    void test201NuovoEsemplare() throws Exception {
        mvc.perform(post("/api/pubblicazioni/5/esemplari").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codiceInventario").value(containsString("INV")))
                .andExpect(jsonPath("$.conservazione").value("BUONO"));
    }

    // 409: esemplare gia' in prestito (INV0000003)
    @Test
    @Transactional
    void test409() throws Exception {
        mvc.perform(post("/api/prestiti").contentType(MediaType.APPLICATION_JSON)
                .content("{\"idUtente\": 1, \"idEsemplare\": 3}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.stato").value(409));
    }

    // 422: tessera scaduta (utente 10)
    @Test
    @Transactional
    void test422() throws Exception {
        mvc.perform(post("/api/prestiti").contentType(MediaType.APPLICATION_JSON)
                .content("{\"idUtente\": 10, \"idEsemplare\": 11}"))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.stato").value(422));
    }

    /*
     * page e size non validi: 200, prima pagina da 20 (Paginazione), non
     * 500. Vale per il catalogo e per i prestiti scaduti.
     */
    @Test
    void testPaginaNonValida() throws Exception {
        mvc.perform(get("/api/pubblicazioni?page=-1&size=0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pagina").value(0))
                .andExpect(jsonPath("$.dimensione").value(20));
        mvc.perform(get("/api/prestiti/scaduti?size=0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dimensione").value(20));
    }
}
