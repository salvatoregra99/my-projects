package com.salvatore.tracker_spese.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.salvatore.tracker_spese.entity.Categoria;
import com.salvatore.tracker_spese.service.CategoriaService;

// ! // Riceve le richieste, le passa al service e restituisce la risposta 

/*
 * Endpoint REST per le categorie di spesa.
 * Il controller si occupa solo di HTTP: riceve la richiesta,
 * chiama il service e costruisce la risposta.
 * Le regole di business restano nel service.
 */
@RestController
@RequestMapping("/api/categorie")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    /**
     * GET /api/categorie
     * Restituisce tutte le categorie.
     */
    @GetMapping
    public List<Categoria> trovaTutte() {
        return categoriaService.trovaTutte();
    }

    /**
     * GET /api/categorie/{id}
     * Restituisce una categoria per id.
     * Se non esiste, il service lancia NotFoundException → 404.
     */
    @GetMapping("/{id}")
    public Categoria trovaPerId(@PathVariable Long id) {
        return categoriaService.trovaPerId(id);
    }

    /**
     * POST /api/categorie
     * Crea una nuova categoria.
     * Body atteso: { "nome": "Affitto" }
     * Risposta: 201 Created + la categoria creata.
     */
    @PostMapping
    public ResponseEntity<Categoria> crea(@RequestBody CreaCategoriaRequest request) {
        Categoria creata = categoriaService.crea(request.nome());
        return ResponseEntity.status(HttpStatus.CREATED).body(creata);
    }

    /**
     * PUT /api/categorie/{id}
     * Aggiorna il nome di una categoria esistente.
     */
    @PutMapping("/{id}")
    public Categoria aggiorna(@PathVariable Long id, @RequestBody AggiornaCategoriaRequest request) {
        return categoriaService.aggiorna(id, request.nome());
    }

    /**
     * DELETE /api/categorie/{id}
     * Elimina una categoria.
     * Risposta: 204 No Content.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void elimina(@PathVariable Long id) {
        categoriaService.elimina(id);
    }

    // ------------------------------------------------------------------
    // DTO di request (record Java 16+)
    // ------------------------------------------------------------------

    /**
     * Body per la creazione.
     * Esempio JSON: { "nome": "Carburante" }
     */
    public record CreaCategoriaRequest(String nome) {
    }

    /**
     * Body per l'aggiornamento.
     * Esempio JSON: { "nome": "Nuovo nome" }
     */
    public record AggiornaCategoriaRequest(String nome) {
    }
}