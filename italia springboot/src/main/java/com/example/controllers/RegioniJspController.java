package com.example.controllers;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.model.Regione;
import com.example.services.RegioniService;

@Controller
@RequestMapping("/jregioni")
public class RegioniJspController {
    public static final String PARM_REGIONI_LIST = "model.regioni";
    private final RegioniService service;

    public RegioniJspController(RegioniService service) {
        this.service = service;
    }

    @GetMapping
    public String getRegioniList(Model model) {
        List<Regione> regioni = service.findAllRegioni();

        // mettere l'elenco delle regioni nel model
        model.addAttribute(PARM_REGIONI_LIST, regioni);

        return "regioni";
    }

}
