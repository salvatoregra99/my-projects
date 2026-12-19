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

import com.example.biblioteca.dto.EsemplareDto;
import com.example.biblioteca.dto.EsemplareRichiestaDto;
import com.example.biblioteca.dto.PaginaDto;
import com.example.biblioteca.dto.PubblicazioneDto;
import com.example.biblioteca.dto.PubblicazioneSinteticaDto;
import com.example.biblioteca.services.EsemplariService;
import com.example.biblioteca.services.PubblicazioniService;

/*
 * API REST del catalogo, e acquisto di nuovi esemplari.
 * Il controller non contiene logica: riceve, chiama il service, restituisce.
 * Gli errori (404, ...) li lancia il service come eccezioni e li traduce
 * GestoreErrori.
 */
@RestController
@RequestMapping("/api/pubblicazioni")
public class PubblicazioniRestController {

    private final PubblicazioniService service;
    private final EsemplariService esemplariService;

    public PubblicazioniRestController(PubblicazioniService service, EsemplariService esemplariService) {
        this.service = service;
        this.esemplariService = esemplariService;
    }

    /*
     * GET /api/pubblicazioni?titolo=&editore=&anno=&lingua=&page=0&size=20
     * Tutti i parametri sono facoltativi (required = false -> null se assente).
     */
    @GetMapping
    public PaginaDto<PubblicazioneSinteticaDto> cerca(
            @RequestParam(name = "titolo", required = false) String titolo,
            @RequestParam(name = "editore", required = false) String editore,
            @RequestParam(name = "anno", required = false) Short anno,
            @RequestParam(name = "lingua", required = false) String lingua,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {
        return service.cerca(titolo, editore, anno, lingua, page, size);
    }

    // GET /api/pubblicazioni/{id}: dettaglio, oppure 404
    @GetMapping("/{id}")
    public PubblicazioneDto dettaglio(@PathVariable(name = "id") Integer id) {
        return service.dettaglio(id);
    }

    /*
     * POST /api/pubblicazioni/{id}/esemplari: nuova copia.
     * @ResponseStatus(CREATED): la risposta e' 201 invece di 200.
     */
    @PostMapping("/{id}/esemplari")
    @ResponseStatus(HttpStatus.CREATED)
    public EsemplareDto nuovoEsemplare(@PathVariable(name = "id") Integer id,
            @RequestBody EsemplareRichiestaDto richiesta) {
        return esemplariService.nuovo(id, richiesta);
    }
}
