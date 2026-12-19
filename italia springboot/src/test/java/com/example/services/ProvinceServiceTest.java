package com.example.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.model.Provincia;

@SpringBootTest
public class ProvinceServiceTest {
    private static final Logger logger = LoggerFactory.getLogger(ProvinceServiceTest.class);
    private @Autowired ProvinceService service;

    @Test
    void testFindAllProvince() {
        List<Provincia> province = service.findAllProvince();
        assertTrue(province.size() == 110);
        province.forEach(p -> logger.info("+++ {}", p));
    }

    /*
     * Le province del Piemonte (id regione 1) per la seconda tendina di
     * /jcomuni. Le sigle si confrontano in ordine: l'ordine e' parte del
     * contratto del metodo (OrderByNome).
     */
    @Test
    void testFindProvinceByRegione() {
        List<Provincia> province = service.findProvinceByRegione(1);

        List<String> sigle = province.stream()
                .map(Provincia::getSiglaAutomobilistica)
                .toList();
        assertEquals(List.of("AL", "AT", "BI", "CN", "NO", "TO", "VB", "VC"), sigle);
    }
}
