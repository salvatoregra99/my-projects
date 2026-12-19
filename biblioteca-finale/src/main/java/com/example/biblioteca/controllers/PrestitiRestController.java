package com.example.biblioteca.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.biblioteca.dto.PaginaDto;
import com.example.biblioteca.dto.PrestitoDto;
import com.example.biblioteca.dto.PrestitoRichiestaDto;
import com.example.biblioteca.services.PrestitiService;

import jakarta.validation.Valid;

/*
 * API REST dei prestiti.
 */
@RestController
@RequestMapping("/api/prestiti")
public class PrestitiRestController {

    private final PrestitiService service;

    public PrestitiRestController(PrestitiService service) {
        this.service = service;
    }

    // POST /api/prestiti con { "idUtente": 7, "idEsemplare": 1 }: 201
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PrestitoDto apri(@Valid @RequestBody PrestitoRichiestaDto richiesta) {
        return service.apri(richiesta);
    }

    /*
     * POST /api/prestiti/{id}/restituzione, senza corpo.
     * POST e non PUT: la restituzione e' un'azione, non la sostituzione
     * di una risorsa.
     */
    @PostMapping("/{id}/restituzione")
    public PrestitoDto restituisci(@PathVariable(name = "id") Integer id) {
        return service.restituisci(id);
    }

    // GET /api/prestiti/scaduti?page=0&size=20
    @GetMapping("/scaduti")
    public PaginaDto<PrestitoDto> scaduti(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {
        return service.scaduti(page, size);
    }
}
