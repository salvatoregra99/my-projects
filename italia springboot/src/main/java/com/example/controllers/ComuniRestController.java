package com.example.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.dto.ComuneDto;
import com.example.services.ComuniService;

/*
 * Primo controller REST dell'applicazione: restituisce JSON, non una vista.
 *
 * @RestController = @Controller + @ResponseBody: il valore restituito dal
 * metodo non e' il nome di una JSP, ma l'oggetto da serializzare in JSON
 * (lo fa Jackson, gia' presente con spring-boot-starter-webmvc).
 *
 * Il controller espone solo DTO, mai entity: il JSON e' il contratto con
 * chi chiama, e non deve cambiare se cambia la tabella.
 */
@RestController
@RequestMapping("/api/comuni")
public class ComuniRestController {

    private final ComuniService service;

    public ComuniRestController(ComuniService service) {
        this.service = service;
    }

    /*
     * GET /api/comuni/{id}: dettaglio di un comune.
     * - comune trovato  -> 200 con il ComuneDto nel corpo;
     * - comune assente  -> 404 senza corpo.
     * L'Optional del service si traduce direttamente nei due casi:
     * map costruisce la risposta 200, orElseGet quella 404.
     * Un id non numerico (/api/comuni/abc) non arriva qui: 400 Bad Request.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ComuneDto> getComune(@PathVariable(name = "id") Integer id) {
        return service.findComuneDtoById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /*
     * GET /api/comuni?idProvincia=1  -> i comuni di una provincia
     * GET /api/comuni?idRegione=1    -> i comuni di una regione
     * Uno dei due filtri e' obbligatorio: l'elenco completo (circa 8.000
     * comuni) non viene mai esposto. Senza filtri: 400 Bad Request.
     * Con entrambi vale idProvincia, il filtro piu' stretto.
     * Filtro su un id inesistente: 200 con lista vuota.
     *
     * Entrambi i parametri sono facoltativi (null se assenti) e la scelta
     * e' fatta nel metodo: ResponseEntity permette di restituire 400.
     */
    @GetMapping
    public ResponseEntity<List<ComuneDto>> getComuni(
            @RequestParam(name = "idProvincia", required = false) Integer idProvincia,
            @RequestParam(name = "idRegione", required = false) Integer idRegione) {
        if (idProvincia != null) {
            return ResponseEntity.ok(service.findComuniDtoByProvincia(idProvincia));
        }
        if (idRegione != null) {
            return ResponseEntity.ok(service.findComuniDtoByRegione(idRegione));
        }
        return ResponseEntity.badRequest().build();
    }

}
