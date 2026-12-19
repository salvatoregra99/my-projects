package com.example.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.dto.RegioneDto;
import com.example.model.Regione;
import com.example.services.RegioniService;

@RestController
@RequestMapping("/api/regioni")
@CrossOrigin // (origins = "http://localhost:5500")

public class RegioniRestController {
    private final RegioniService service;

    public RegioniRestController(RegioniService service) {
        this.service = service;
    }

    @GetMapping
    public List<Regione> getRegioni() {
        return service.findAllRegioni();
    }

    // ask for a PATH VARIABLE ==> /api/regioni/5 ==> il json del veneto
    @GetMapping("/{id}")
    public Regione getRegioniById(@PathVariable(name = "id") Integer id) {
        return service.findRegioneById(id);
    }

    @GetMapping("/dto")
    public List<RegioneDto> getRegioniDto() {
        return service.findAllRegioniDto();
    }

    // ask for a PATH VARIABLE ==> /api/regioni/5 ==> il json del veneto
    @GetMapping("/dto/{id}")
    public Regione getRegioniDtoById(@PathVariable(name = "id") Integer id) {
        return service.findRegioneById(id);
    }
}
