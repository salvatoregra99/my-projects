package com.example.controllers;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.model.Comune;
import com.example.model.Provincia;
import com.example.model.Regione;
import com.example.services.ComuniService;
import com.example.services.ProvinceService;
import com.example.services.RegioniService;

/*
 * Elenco dei comuni scelti per regione e provincia, in tre passi sulla stessa URL:
 *
 *   /jcomuni                          tendina delle regioni
 *   /jcomuni?idRegione=1              + tendina delle province della regione
 *   /jcomuni?idRegione=1&idProvincia=1  + tabella dei comuni della provincia
 *
 * I parametri sono facoltativi: ognuno che arriva aggiunge un pezzo alla
 * pagina. Il controller usa tre service, uno per entita'.
 */
@Controller
@RequestMapping("/jcomuni")
public class ComuniJspController {
    public static final String PARM_REGIONI_LIST = "model.regioni";
    public static final String PARM_PROVINCE_LIST = "model.province";
    public static final String PARM_COMUNI_LIST = "model.comuni";
    public static final String PARM_ID_REGIONE = "model.idRegione";
    public static final String PARM_ID_PROVINCIA = "model.idProvincia";

    private final RegioniService regioniService;
    private final ProvinceService provinceService;
    private final ComuniService comuniService;

    public ComuniJspController(RegioniService regioniService,
            ProvinceService provinceService,
            ComuniService comuniService) {
        this.regioniService = regioniService;
        this.provinceService = provinceService;
        this.comuniService = comuniService;
    }

    @GetMapping
    public String getComuniList(
            // nome esplicito: non dipende dal flag -parameters del compilatore
            @RequestParam(name = "idRegione", required = false) Integer idRegione,
            @RequestParam(name = "idProvincia", required = false) Integer idProvincia,
            Model model) {

        // 1. le regioni servono sempre: riempiono la prima tendina
        List<Regione> regioni = regioniService.findAllRegioni();

        // 2. le province solo se e' stata scelta una regione
        List<Provincia> province = List.of();
        if (idRegione != null) {
            province = provinceService.findProvinceByRegione(idRegione);
        }

        // 3. i comuni solo se e' stata scelta anche una provincia
        List<Comune> comuni = List.of();
        if (idProvincia != null) {
            comuni = comuniService.findComuniByProvincia(idProvincia);
        }

        // le liste (eventualmente vuote, mai null) e le scelte fatte, per la JSP
        model.addAttribute(PARM_REGIONI_LIST, regioni);
        model.addAttribute(PARM_PROVINCE_LIST, province);
        model.addAttribute(PARM_COMUNI_LIST, comuni);
        model.addAttribute(PARM_ID_REGIONE, idRegione);
        model.addAttribute(PARM_ID_PROVINCIA, idProvincia);

        return "comuni";
    }

}
