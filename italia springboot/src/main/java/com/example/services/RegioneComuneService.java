package com.example.services;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.dto.ComuniRef;
import com.example.dto.RegioneComuneDto;
import com.example.dto.RegioneDto;
import com.example.model.Comune;
import com.example.model.Provincia;
import com.example.model.Regione;
import com.example.repositories.ComuniRepository;
import com.example.repositories.RegioneComuneRepository;
import com.example.repositories.RegioniRepository;

@Service
public class RegioneComuneService {
    private static final Logger logger = LoggerFactory.getLogger(RegioneComuneService.class);
    private final RegioneComuneRepository repo;
    private final RegioniRepository regioneRepo;

    public RegioneComuneService(RegioneComuneRepository repo, RegioniRepository regioneRepo) {
        this.repo = repo;
        this.regioneRepo = regioneRepo;
    }

    public RegioneComuneDto findRegioneDtoByIdRegioneOrderByNome(Integer idRegione) {
        //Se Regione non trovata rilanciare Illegal Argument Exceptions
        //Trovare la regione da RegioniRepository
        

        Optional<Regione> regione = regioneRepo.findById(idRegione);
        if (regione.isEmpty()) {
            throw new IllegalArgumentException("Regione " + idRegione +" non trovato!");
        }
        //Trovare l'elenco dei comuni che appartengono alla regione tramite RegioniComuniRepository
        List<Comune> comuni = repo.findByIdRegioneOrderByNome(idRegione);
        List<ComuniRef> comRef = new ArrayList<>();
        for (Comune c : comuni) {
            comRef.add(new ComuniRef(c.getId(),c.getNome(),c.getCodiceCatastale(),c.getCapoluogoProvincia()!=null));
        }
        //Instanziare il DTO
        return new RegioneComuneDto(
            regione.get().getId(),
            regione.get().getNome(),
            comRef
            
        );

        
        /*
         * repo.findByIdRegioneOrderByNome(idRegione)
         * .stream()
         * .collect(Collectors.toMap(Comune::getId, Function.identity()));
         * 
         */

    }

}
