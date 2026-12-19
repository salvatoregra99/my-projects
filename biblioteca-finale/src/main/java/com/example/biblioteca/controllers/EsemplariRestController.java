package com.example.biblioteca.controllers;

import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.biblioteca.dto.ConservazioneRichiestaDto;
import com.example.biblioteca.dto.EsemplareDto;
import com.example.biblioteca.services.EsemplariService;

import jakarta.validation.Valid;

/*
 * API REST degli esemplari: cambio di conservazione e ritiro.
 */
@RestController
@RequestMapping("/api/esemplari")
public class EsemplariRestController {

    private final EsemplariService service;

    public EsemplariRestController(EsemplariService service) {
        this.service = service;
    }

    /*
     * PATCH /api/esemplari/{id} con { "conservazione": "RITIRATO" }
     * PATCH e non PUT: si modifica un solo campo, non l'intero esemplare.
     * @Valid fa controllare le annotazioni del DTO (@NotNull): se fallisce,
     * Spring lancia MethodArgumentNotValidException -> 400.
     */
    @PatchMapping("/{id}")
    public EsemplareDto cambiaConservazione(@PathVariable(name = "id") Integer id,
            @Valid @RequestBody ConservazioneRichiestaDto richiesta) {
        return service.cambiaConservazione(id, richiesta);
    }
}
