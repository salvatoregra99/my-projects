package com.example.services;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.dto.ProvinciaDto;
import com.example.dto.RegioneRef;
import com.example.model.Provincia;
import com.example.model.Regione;
import com.example.repositories.ProvinceRepository;
import com.example.repositories.RegioniRepository;

@Service
public class ProvinceService {

    private static final Logger logger = LoggerFactory.getLogger(ProvinceService.class);

    private final ProvinceRepository repo;
    // serve per comporre il DTO: la regione della provincia
    private final RegioniRepository regioniRepo;

    public ProvinceService(ProvinceRepository repo, RegioniRepository regioniRepo) {
        this.repo = repo;
        this.regioniRepo = regioniRepo;
    }

    public List<Provincia> findAllProvince() {
        Iterable<Provincia> province = repo.findAll();
        List<Provincia> returnProvince = new ArrayList<>();
        for (Provincia p : province) {
            // logger.debug("provincia trovata==> {}", r);
            returnProvince.add(p);
        }
        return returnProvince;
    }

    /*
     * Le province di una regione, in ordine di nome: alimentano la seconda
     * tendina della pagina dei comuni.
     */
    public List<Provincia> findProvinceByRegione(Integer idRegione) {
        List<Provincia> province = repo.findByIdRegioneOrderByNome(idRegione);
        logger.debug("regione {}: {} province", idRegione, province.size());
        return province;
    }

    /*
     * Tutte le province come DTO, in ordine di nome.
     * Stesso schema di ComuniService.findComuniDtoByRegione: le 20 regioni
     * si leggono una volta sola e vanno in una Map id -> Regione, poi ogni
     * provincia trova la sua regione in memoria.
     * Totale: 2 query (regioni, province) invece di 1 + 110.
     */
    public List<ProvinciaDto> findAllProvinceDtoOld() {
        Map<Integer, Regione> regioni = StreamSupport.stream(regioniRepo.findAll().spliterator(), false)
                .collect(Collectors.toMap(Regione::getId, Function.identity())); // query 1

        List<ProvinciaDto> province = StreamSupport.stream(repo.findAll().spliterator(), false) // query 2
                .map(p -> toDto(p, regioni.get(p.getIdRegione())))
                .sorted(Comparator.comparing(ProvinciaDto::nome))
                .toList();
        logger.debug("{} province", province.size());
        return province;
    }

    public List<ProvinciaDto> findAllProvinceDto() {

        List<Provincia> provinceList = findAllProvince();
        Iterable<Regione> regioniIt = regioniRepo.findAll();

        Map<Integer, Regione> regioniMap = new HashMap<>();
        for (Regione r : regioniIt) {
            regioniMap.put(r.getId(), r);
        }

        List<ProvinciaDto> province = new ArrayList<>();
        for (Provincia p : provinceList) {
            Regione r = regioniMap.get(p.getIdRegione());
            RegioneRef rRef = new RegioneRef(
                    r.getId(),
                    r.getNome());
            ProvinciaDto pDto = new ProvinciaDto(
                    p.getId(),
                    p.getNome(),
                    p.getSiglaAutomobilistica(),
                    rRef);
        }

        return province;
    }

    /*
     * Le province di una regione come DTO. La regione e' una sola per tutte:
     * si legge una volta. Regione inesistente: lista vuota.
     * Totale: 2 query.
     */
    public List<ProvinciaDto> findProvinceDtoByRegione(Integer idRegione) {
        Optional<Regione> regione = regioniRepo.findById(idRegione); // query 1
        if (regione.isEmpty()) {
            return List.of();
        }
        return repo.findByIdRegioneOrderByNome(idRegione) // query 2
                .stream()
                .map(p -> toDto(p, regione.get()))
                .toList();
    }

    /*
     * Il dettaglio di una provincia. Optional vuoto se non esiste: il
     * controller lo traduce in 404. Totale: 2 query.
     */
    public Optional<ProvinciaDto> findProvinciaDtoById(Integer id) {
        return repo.findById(id)
                .map(p -> toDto(p, regioniRepo.findById(p.getIdRegione()).orElseThrow()));
    }

    /*
     * Composizione: riceve la regione gia' letta, cosi' il metodo non fa
     * query e chi lo chiama decide come procurarsela (Map o findById).
     */
    private ProvinciaDto toDto(Provincia p, Regione r) {
        return new ProvinciaDto(
                p.getId(),
                p.getNome(),
                p.getSiglaAutomobilistica(),
                new RegioneRef(r.getId(), r.getNome()));
    }
}
