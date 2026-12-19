package com.example.services;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.dto.ComuneDto;
import com.example.dto.ProvinciaRef;
import com.example.dto.RegioneRef;
import com.example.model.Comune;
import com.example.model.Provincia;
import com.example.model.Regione;
import com.example.repositories.ComuniRepository;
import com.example.repositories.ProvinceRepository;
import com.example.repositories.RegioniRepository;

@Service
public class ComuniService {

    private static final Logger logger = LoggerFactory.getLogger(ComuniService.class);

    private final ComuniRepository repo;
    // servono per comporre il DTO: provincia e regione del comune
    private final ProvinceRepository provinceRepo;
    private final RegioniRepository regioniRepo;

    public ComuniService(ComuniRepository repo,
            ProvinceRepository provinceRepo,
            RegioniRepository regioniRepo) { // wiring automatico
        this.repo = repo;
        this.provinceRepo = provinceRepo;
        this.regioniRepo = regioniRepo;
    }

    /*
     * I comuni di una provincia, in ordine di nome. Non c'e' un findAllComuni:
     * l'elenco completo (circa 7.900 righe) non serve a nessuna pagina.
     */
    public List<Comune> findComuniByProvincia(Integer idProvincia) {
        List<Comune> comuni = repo.findByIdProvinciaOrderByNome(idProvincia);
        logger.debug("provincia {}: {} comuni", idProvincia, comuni.size());
        return comuni;
    }

    /*
     * Il dettaglio di un comune come DTO, con provincia e regione annidate.
     * Optional vuoto se il comune non esiste: sara' il controller a
     * tradurlo in 404.
     * Costo: tre query (comune, provincia, regione). Va bene per un singolo
     * comune; per una lista lo stesso schema darebbe l'N+1.
     */
    public Optional<ComuneDto> findComuneDtoById(Integer id) {
        return repo.findById(id).map(this::toDto);
    }

    /*
     * I comuni di una regione come DTO, in ordine di nome.
     *
     * Riusare toDto in un ciclo sarebbe l'N+1: per ogni comune una query
     * per la provincia e una per la regione. Sul Piemonte (1202 comuni)
     * 1 + 1202 + 1202 = 2405 query.
     *
     * Qui invece si leggono prima, una volta sola, la regione e le sue
     * province; le province vanno in una Map id -> Provincia, e la
     * composizione di ogni comune diventa una lettura in memoria.
     * Totale: 3 query, qualunque sia il numero dei comuni.
     *
     * Regione inesistente: lista vuota (per un elenco non e' un errore).
     */
    public List<ComuneDto> findComuniDtoByRegione(Integer idRegione) {
        Optional<Regione> regione = regioniRepo.findById(idRegione);     // query 1
        if (regione.isEmpty()) {
            return List.of();
        }
        RegioneRef regioneRef = new RegioneRef(regione.get().getId(), regione.get().getNome());

        // query 2: le province della regione, indicizzate per id
        Map<Integer, Provincia> province = provinceRepo.findByIdRegioneOrderByNome(idRegione)
                .stream()
                .collect(Collectors.toMap(Provincia::getId, Function.identity()));

        // query 3: i comuni; da qui in poi nessun accesso al database
        List<ComuneDto> comuni = repo.findByIdRegioneOrderByNome(idRegione)
                .stream()
                .map(c -> {
                    Provincia p = province.get(c.getIdProvincia());
                    return new ComuneDto(
                            c.getId(),
                            c.getNome(),
                            c.getCodiceCatastale(),
                            Integer.valueOf(1).equals(c.getCapoluogoProvincia()),
                            new ProvinciaRef(p.getId(), p.getNome(), p.getSiglaAutomobilistica()),
                            regioneRef);
                })
                .toList();
        logger.debug("regione {}: {} comuni", idRegione, comuni.size());
        return comuni;
    }

    /*
     * I comuni di una provincia come DTO, in ordine di nome.
     * Provincia e regione sono una sola per tutti i comuni: si leggono
     * una volta, e non serve nemmeno la Map. Totale: 3 query.
     * Provincia inesistente: lista vuota.
     */
    public List<ComuneDto> findComuniDtoByProvincia(Integer idProvincia) {
        Optional<Provincia> provincia = provinceRepo.findById(idProvincia);   // query 1
        if (provincia.isEmpty()) {
            return List.of();
        }
        Provincia p = provincia.get();
        Regione r = regioniRepo.findById(p.getIdRegione()).orElseThrow();     // query 2

        ProvinciaRef provinciaRef = new ProvinciaRef(p.getId(), p.getNome(), p.getSiglaAutomobilistica());
        RegioneRef regioneRef = new RegioneRef(r.getId(), r.getNome());

        return repo.findByIdProvinciaOrderByNome(idProvincia)                 // query 3
                .stream()
                .map(c -> new ComuneDto(
                        c.getId(),
                        c.getNome(),
                        c.getCodiceCatastale(),
                        Integer.valueOf(1).equals(c.getCapoluogoProvincia()),
                        provinciaRef,
                        regioneRef))
                .toList();
    }

    /*
     * Composizione del DTO a partire dall'entity piatta: le foreign key
     * numeriche diventano provincia e regione lette dai loro repository.
     * orElseThrow: un comune senza provincia o regione violerebbe le FK del
     * database, quindi e' un errore di dati, non un caso da gestire.
     */
    private ComuneDto toDto(Comune c) {
        Provincia p = provinceRepo.findById(c.getIdProvincia()).orElseThrow();
        Regione r = regioniRepo.findById(c.getIdRegione()).orElseThrow();

        return new ComuneDto(
                c.getId(),
                c.getNome(),
                c.getCodiceCatastale(),
                // CAPOLUOGO_PROVINCIA ammette NULL: equals non fallisce sul null
                Integer.valueOf(1).equals(c.getCapoluogoProvincia()),
                new ProvinciaRef(p.getId(), p.getNome(), p.getSiglaAutomobilistica()),
                new RegioneRef(r.getId(), r.getNome()));
    }

}
