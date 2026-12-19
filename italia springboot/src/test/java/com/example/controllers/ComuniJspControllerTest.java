package com.example.controllers;

import static com.example.controllers.ComuniJspController.*;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/*
 * Test del controller /jcomuni con MockMvc: la richiesta HTTP e' simulata,
 * senza avviare Tomcat. Il controller, i service e i repository sono veri,
 * e anche il database (server del corso sulla 9001).
 *
 * MockMvc NON rende la JSP: si ferma al forward. Si verificano quindi
 * il nome della vista, l'URL del forward e gli attributi del model, cioe'
 * esattamente cio' che il controller consegna alla JSP.
 *
 * Gli attesi sono quelli del database del corso (2026-11-20):
 * 20 regioni; 8 province del Piemonte (id 1); 315 comuni di Torino (id 1).
 */
@SpringBootTest
@AutoConfigureMockMvc
public class ComuniJspControllerTest {

    private final MockMvc mvc;

    public ComuniJspControllerTest(MockMvc mvc) {
        this.mvc = mvc;
    }

    /* passo 1: nessun parametro, solo la tendina delle regioni */
    @Test
    void senzaParametri() throws Exception {
        mvc.perform(get("/jcomuni"))
                .andExpect(status().isOk())
                .andExpect(view().name("comuni"))
                .andExpect(forwardedUrl("/jsp/comuni.jsp"))
                .andExpect(model().attribute(PARM_REGIONI_LIST, hasSize(20)))
                .andExpect(model().attribute(PARM_PROVINCE_LIST, empty()))
                .andExpect(model().attribute(PARM_COMUNI_LIST, empty()))
                .andExpect(model().attribute(PARM_ID_REGIONE, nullValue()));
    }

    /* passo 2: scelta la regione, arrivano le sue province */
    @Test
    void conRegione() throws Exception {
        mvc.perform(get("/jcomuni").param("idRegione", "1"))
                .andExpect(status().isOk())
                .andExpect(model().attribute(PARM_ID_REGIONE, 1))
                .andExpect(model().attribute(PARM_PROVINCE_LIST, hasSize(8)))
                .andExpect(model().attribute(PARM_COMUNI_LIST, empty()));
    }

    /* passo 3: scelte regione e provincia, arrivano i comuni */
    @Test
    void conRegioneEProvincia() throws Exception {
        mvc.perform(get("/jcomuni").param("idRegione", "1").param("idProvincia", "1"))
                .andExpect(status().isOk())
                .andExpect(model().attribute(PARM_ID_PROVINCIA, 1))
                .andExpect(model().attribute(PARM_PROVINCE_LIST, hasSize(8)))
                .andExpect(model().attribute(PARM_COMUNI_LIST, hasSize(315)));
    }

    /* un parametro non numerico non arriva al controller: 400 Bad Request */
    @Test
    void parametroNonNumerico() throws Exception {
        mvc.perform(get("/jcomuni").param("idRegione", "abc"))
                .andExpect(status().isBadRequest());
    }
}
