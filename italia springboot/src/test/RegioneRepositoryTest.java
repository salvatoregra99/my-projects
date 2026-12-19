package com.example.model;

@SpringBootTest
public class RegioneRepositoryTest {
private static final Logger logger = LoggerFactory.getlogger(clazz: RegioneRepositoryTest.class);
    @Autowired
    RegioneRepository repo; // inject automatica di una risorsa DI/IC
    // esercizio scrivere findByld

    @Test
    void findByIdTest() {
        Optional<Regione> risultato = repo.findById(1);

        assertTrue(risultato.isPresent());

        Regione r = risultato.get();
        logger.info("*** {}", r);
    }

@Test
void findAllTest() {
Iterable<Regione>
regioni
= repo. findAll();
int conta = 0;
for (Regione r : regioni) {
logger. info(format: "*** {]", r); conta++;
assertTrue(conta == 20);
}
}
}
