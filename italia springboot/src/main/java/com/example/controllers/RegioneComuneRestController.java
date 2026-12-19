package com.example.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.dto.RegioneComuneDto;
import com.example.services.RegioneComuneService;

@RestController
@RequestMapping("/api/regionecomune")
public class RegioneComuneRestController {
    
    private final RegioneComuneService service;

    public RegioneComuneRestController(RegioneComuneService service){
        this.service = service;
    }

    @GetMapping
    public RegioneComuneDto getComune(@RequestParam(name= "idRegione", required = false) Integer idRegione){
        return service.findRegioneDtoByIdRegioneOrderByNome(idRegione);
        
    }
}
