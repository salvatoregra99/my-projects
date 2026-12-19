package com.example.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.dto.ProvinciaDto;
import com.example.services.ProvinceService;

/*
 * API REST delle province. Espone solo DTO (ProvinciaDto).
 */
@RestController
@RequestMapping("/api/province")
public class ProvinceRestController {

    private final ProvinceService service;

    public ProvinceRestController(ProvinceService service) {
        this.service = service;
    }

    /*
     * GET /api/province               -> tutte le province (110)
     * GET /api/province?idRegione=1   -> solo quelle della regione
     * Le province sono poche: l'elenco completo si puo' esporre, e il
     * filtro e' facoltativo (required = false, quindi null se assente).
     */
    @GetMapping
    public List<ProvinciaDto> getProvince(
            @RequestParam(name = "idRegione", required = false) Integer idRegione) {
        if (idRegione == null) {
            return service.findAllProvinceDto();
        }
        return service.findProvinceDtoByRegione(idRegione);
    }

    /*
     * GET /api/province/{id}: 200 con il DTO, 404 se la provincia non esiste.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProvinciaDto> getProvincia(@PathVariable(name = "id") Integer id) {
        return service.findProvinciaDtoById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

}
