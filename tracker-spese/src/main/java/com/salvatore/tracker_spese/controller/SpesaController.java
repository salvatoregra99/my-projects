package com.salvatore.tracker_spese.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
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

import com.salvatore.tracker_spese.dto.SpesaDto;
import com.salvatore.tracker_spese.service.SpesaService;

// ! // Riceve le richieste, le passa al service e restituisce la risposta

/*
 * Endpoint REST per le spese.
 * Il controller si occupa solo di HTTP: riceve la richiesta,
 * chiama il service e costruisce la risposta.
 * Le regole di business restano nel service.
 */
@RestController
@RequestMapping("/api/spese")
public class SpesaController {

    private final SpesaService spesaService;

    public SpesaController(SpesaService spesaService) {
        this.spesaService = spesaService;
    }

    /**
     * GET /api/spese
     * Restituisce tutte le spese.
     */
    @GetMapping
    public List<SpesaDto> trovaTutte() {
        return spesaService.trovaTutte().stream()
                .map(SpesaDto::da)
                .toList();
    }

    /**
     * GET /api/spese/{id}
     * Se la spesa non esiste, il service lancia NotFoundException → 404.
     */
    @GetMapping("/{id}")
    public SpesaDto trovaPerId(@PathVariable Long id) {
        return SpesaDto.da(spesaService.trovaPerId(id));
    }

    /**
     * GET /api/spese/categoria/{categoriaId}
     * Restituisce le spese di una categoria.
     * Se la categoria non esiste → 404.
     */
    @GetMapping("/categoria/{categoriaId}")
    public List<SpesaDto> trovaPerCategoria(@PathVariable Long categoriaId) {
        return spesaService.trovaPerCategoria(categoriaId).stream()
                .map(SpesaDto::da)
                .toList();
    }

    /**
     * POST /api/spese
     * Body atteso: { "descrizione": "Pieno auto", "importo": 45.50,
     * "data": "2026-12-01", "categoriaId": 1 }
     * Risposta: 201 Created + la spesa creata.
     */
    @PostMapping
    public ResponseEntity<SpesaDto> crea(@RequestBody CreaSpesaRequest request) {
        var creata = spesaService.crea(
                request.descrizione(),
                request.importo(),
                request.data(),
                request.categoriaId());
        return ResponseEntity.status(HttpStatus.CREATED).body(SpesaDto.da(creata));
    }

    /**
     * PUT /api/spese/{id}
     * Aggiorna tutti i campi di una spesa esistente.
     */
    @PutMapping("/{id}")
    public SpesaDto aggiorna(@PathVariable Long id, @RequestBody AggiornaSpesaRequest request) {
        var aggiornata = spesaService.aggiorna(
                id,
                request.descrizione(),
                request.importo(),
                request.data(),
                request.categoriaId());
        return SpesaDto.da(aggiornata);
    }

    /**
     * DELETE /api/spese/{id}
     * Risposta: 204 No Content.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void elimina(@PathVariable Long id) {
        spesaService.elimina(id);
    }

    // ------------------------------------------------------------------
    // DTO di request (record Java 16+)
    // ------------------------------------------------------------------

    /**
     * Body per la creazione.
     * Esempio JSON: { "descrizione": "Cena", "importo": 30.00,
     * "data": "2026-12-20", "categoriaId": 2 }
     */
    public record CreaSpesaRequest(
            String descrizione,
            BigDecimal importo,
            LocalDate data,
            Long categoriaId) {
    }

    /**
     * Body per l'aggiornamento: ha gli stessi campi della creazione.
     */
    public record AggiornaSpesaRequest(
            String descrizione,
            BigDecimal importo,
            LocalDate data,
            Long categoriaId) {
    }
}
