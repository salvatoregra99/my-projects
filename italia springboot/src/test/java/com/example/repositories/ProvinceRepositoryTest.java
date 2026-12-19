package com.example.repositories;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import com.example.model.Provincia;

@SpringBootTest 
public class ProvinceRepositoryTest {
    private static final Logger logger = LoggerFactory.getLogger(ProvinceRepositoryTest.class);

    @Autowired 
    ProvinceRepository repo;

    @Test
    void findById() {
        Integer id = 3;
        Optional<Provincia> province = repo.findById(id);

        assertTrue(province.isPresent(), "Provincia con id " + id + " non trovata");

        Provincia risultatoP = province.get();
        logger.info("*** {}", risultatoP);
        assertEquals(id, risultatoP.getId());
    }
    @Test
    void findAllTest() {
        Iterable<Provincia> province = repo.findAll();
        long conta = repo.count();
        for (Provincia p : province) {
            logger.info("*** {}", p);
        }
        assertTrue(conta == 110);
    }

    /*
     * Query derivata findByIdRegioneOrderByNome: le province del Piemonte
     * (id regione 1), in ordine di nome. Attesi letti dal database del corso
     * il 2026-11-20: 8 province, da Alessandria a Vercelli.
     */
    @Test
    void findByIdRegioneOrderByNome() {
        List<Provincia> province = repo.findByIdRegioneOrderByNome(1);

        assertEquals(8, province.size());
        assertEquals("Alessandria", province.get(0).getNome());
        assertEquals("Vercelli", province.get(province.size() - 1).getNome());
        // ogni provincia restituita appartiene davvero alla regione chiesta
        province.forEach(p -> assertEquals(1, p.getIdRegione()));
    }

    /* una regione che non esiste: lista vuota, non null e nessuna eccezione */
    @Test
    void findByIdRegioneInesistente() {
        List<Provincia> province = repo.findByIdRegioneOrderByNome(99999);

        assertTrue(province.isEmpty());
    }
    @Test
    void testFindAllByOrderByNome() {
        
    }
    @Test
    void testFindByIdRegioneOrderByNome() {
        
    }

}
