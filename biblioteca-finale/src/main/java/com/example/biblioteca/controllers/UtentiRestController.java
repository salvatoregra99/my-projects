package com.example.biblioteca.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.biblioteca.dto.PrestitoDto;
import com.example.biblioteca.dto.UtenteDto;
import com.example.biblioteca.dto.UtenteRichiestaDto;
import com.example.biblioteca.services.PrestitiService;
import com.example.biblioteca.services.UtentiService;

import jakarta.validation.Valid;

/*
 * API REST degli utenti e dei loro prestiti.
 */
@RestController
@RequestMapping("/api/utenti")
public class UtentiRestController {

    private final UtentiService service;
    private final PrestitiService prestitiService;

    public UtentiRestController(UtentiService service, PrestitiService prestitiService) {
        this.service = service;
        this.prestitiService = prestitiService;
    }

    // POST /api/utenti: iscrizione, 201
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UtenteDto iscrivi(@Valid @RequestBody UtenteRichiestaDto richiesta) {
        return service.iscrivi(richiesta);
    }

    // GET /api/utenti/{id}
    @GetMapping("/{id}")
    public UtenteDto leggi(@PathVariable(name = "id") Integer id) {
        return service.leggi(id);
    }

    // PUT /api/utenti/{id}: modifica
    @PutMapping("/{id}")
    public UtenteDto modifica(@PathVariable(name = "id") Integer id,
            @Valid @RequestBody UtenteRichiestaDto richiesta) {
        return service.modifica(id, richiesta);
    }

    /*
     * GET /api/utenti/{id}/prestiti            -> tutti
     * GET /api/utenti/{id}/prestiti?aperti=true -> solo gli aperti
     */
    @GetMapping("/{id}/prestiti")
    public List<PrestitoDto> prestiti(@PathVariable(name = "id") Integer id,
            @RequestParam(name = "aperti", defaultValue = "false") boolean aperti) {
        return prestitiService.diUtente(id, aperti);
    }
}
