package com.example.services;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.model.Regione;

@SpringBootTest
public class RegioniServiceTest {
    private static final Logger logger = LoggerFactory.getLogger(RegioniServiceTest.class);
    // private @Autowired RegioniService service;
    private final RegioniService service;

    public RegioniServiceTest(RegioniService service) {
        this.service = service;
    }

    @Test
    void testFindAllRegioni() {
        List<Regione> regioni = service.findAllRegioni();
        assertEquals(regioni.size(), 20);
        regioni.forEach(r -> logger.info("+++ {}", r));
    }
}
