package com.example.services;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.model.Comune;

/*
 * Test del service dei comuni, sul server del corso (HSQLDB sulla 9001).
 */
@SpringBootTest
public class ComuniServiceTest {

    private final ComuniService service;

    public ComuniServiceTest(ComuniService service) {
        this.service = service;
    }

    /*
     * I comuni della provincia di Torino (id 1): 315, e fra questi un solo
     * capoluogo di provincia, Torino. CAPOLUOGO_PROVINCIA ammette NULL: il
     * confronto Integer.valueOf(1).equals(...) non fallisce sul null.
     */
    @Test
    void testFindComuniByProvincia() {
        List<Comune> comuni = service.findComuniByProvincia(1);

        assertEquals(315, comuni.size());

        List<Comune> capoluoghi = comuni.stream()
                .filter(c -> Integer.valueOf(1).equals(c.getCapoluogoProvincia()))
                .toList();
        assertEquals(1, capoluoghi.size());
        assertEquals("Torino", capoluoghi.get(0).getNome());
    }
}
