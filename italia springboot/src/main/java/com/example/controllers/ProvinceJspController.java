package com.example.controllers;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.model.Provincia;
import com.example.model.Regione;
import com.example.services.ProvinceService;
import com.example.services.RegioniService;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/jprovince")
public class ProvinceJspController {
    public static final String PARM_PROVINCE_LIST = "model.province";
    // ! aggiunte
    public static final String PARM_REGIONI_LIST = "model.regioni";
    public static final String PARM_ID_REGIONE = "idRegione";
    private final ProvinceService service; // * esistente
    private final RegioniService regioniService; // ! aggiunto

    public ProvinceJspController(ProvinceService service, RegioniService regioniService) {
        this.service = service;
        this.regioniService = regioniService;
    }

    @GetMapping
    public String getProvinceList(Model model) {
        List<Provincia> province = service.findAllProvince();

        model.addAttribute(PARM_PROVINCE_LIST, province);

        return "province";
    }

    // ! Province jsp rendere possibile la selezione per regione (non sostituire il metodo esistente, aggiungerne uno nuovo "province2.jsp")

    // * Mostra le province, con selezione per regione
    // * URL: /jprovince/regione tutte le province
    // * idRegione se manca (o e' vuoto) vale null

    @GetMapping("/regione")
    public String getProvinceListByRegione(
            @RequestParam(name = PARM_ID_REGIONE, required = false) Integer idRegione,
            Model model) {
        List<Regione> regioni = regioniService.findAllRegioni();

        List<Provincia> province;
        if (idRegione == null) {
            province = service.findAllProvince();
        } else {
            province = service.findProvinceByRegione(idRegione);
        }

        model.addAttribute(PARM_REGIONI_LIST, regioni);
        model.addAttribute(PARM_PROVINCE_LIST, province);

        return "province2";
    }
}