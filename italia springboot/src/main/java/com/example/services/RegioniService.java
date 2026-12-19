package com.example.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.dto.ProvinciaDto;
import com.example.dto.ProvinciaRef;
import com.example.dto.RegioneDto;
import com.example.model.Provincia;
import com.example.model.Regione;
import com.example.repositories.ProvinceRepository;
import com.example.repositories.RegioniRepository;



@Service
public class RegioniService {
    private static final Logger logger = LoggerFactory.getLogger(RegioniService.class);

    private final RegioniRepository repo;
    private final ProvinceRepository provinceRepo;

    public RegioniService(RegioniRepository repo, ProvinceRepository provinceRepo) { // wiring automatico
        this.repo = repo;
        this.provinceRepo = provinceRepo;
    }

    public List<Regione> findAllRegioni() {
        Iterable<Regione> regioni = repo.findAll();
        List<Regione> returnRegioni = new ArrayList<>();
        for (Regione r : regioni) {
            // logger.debug("regione trovata==> {}", r);
            returnRegioni.add(r);
        }
        return returnRegioni;
    }

    /*
     * Tutte le regioni come DTO, in ordine di nome (dal repository).
     * DA FARE: riempire la lista delle province di ogni regione.
     */
    public List<RegioneDto> findAllRegioniDto() {

        List<Regione> regionilList = findAllRegioni();
        Map<Integer, List<ProvinciaRef>> provinceMap = new HashMap<>();
        for (Provincia p : provinceRepo.findAllByOrderByNome()) {

            ProvinciaRef pRef = new ProvinciaRef(p.getId(), p.getNome(), p.getSiglaAutomobilistica());

            List<ProvinciaRef> Lista = provinceMap.get(p.getIdRegione());
            logger.debug("se è null non trova l'id della regione {}", p.getIdRegione());
            if (Lista == null) {
                logger.trace("la lista è null");
                Lista = new ArrayList<>();
                provinceMap.put(p.getIdRegione(), Lista);

            }

            Lista.add(pRef);
        }
        List<RegioneDto> regioni = new ArrayList<>();

        for (Regione r : repo.findAllByOrderByNome()) {

            List<ProvinciaRef> province = provinceMap.get(r.getId());
            logger.debug(" per la regione {} lista province ritrovata {}", r.getId(), province);
            if (province == null) {
                logger.trace("la lista delle province è null");
                province = new ArrayList<>();

            }
            RegioneDto rDto = new RegioneDto(r.getId(), r.getNome(), province);
            regioni.add(rDto);
        }

        // for (Regione r : repo.findAllByOrderByNome()) {
        // List<ProvinciaRef> province = new ArrayList<>(); // per ora vuota
        // regioni.add(new RegioneDto(r.getId(), r.getNome(), province));
        // }

        logger.debug("{} regioni", regioni.size());
        return regioni;
    }

    /*
     * Una regione come DTO. Optional vuoto se non esiste: il controller
     * lo traduce in 404.
     * DA FARE: riempire la lista delle province della regione.
     */
    public Regione findRegioneById(Integer id) {
        Optional<Regione> regione = repo.findById(id);
        if (regione.isEmpty()) {
            return null;
        }
        return regione.get();
    }

}
