package com.example.biblioteca.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.example.biblioteca.model.Opera;
import com.example.biblioteca.model.Pubblicazione;

/*
 * Test della @OneToMany Opera.pubblicazioni e dei due modi di caricarla.
 *
 * La classe NON e' @Transactional: ogni chiamata al repository apre e chiude
 * la propria transazione, come accade nel controller con open-in-view=false.
 * Dove serve una transazione lunga, il metodo di test la dichiara.
 *
 * Attesi letti con una query diretta il 2026-11-24.
 */
@SpringBootTest
class OperaRepositoryTest {

    @Autowired
    OperaRepository repo;

    /*
     * Dentro una transazione la collezione LAZY si carica al primo accesso
     * (una SELECT in piu', visibile nel log di org.hibernate.SQL).
     * Opera 5, «Cronache della pianura»: pubblicazioni 5 e 6.
     */
    @Test
    @Transactional
    void pubblicazioniInTransazione() {
        Opera opera = repo.findById(5).orElseThrow();

        List<Pubblicazione> pubblicazioni = opera.getPubblicazioni();

        assertEquals(2, pubblicazioni.size());
        assertEquals(List.of(5, 6), pubblicazioni.stream().map(Pubblicazione::getIdPubblicazione).sorted().toList());
    }

    /*
     * Fuori transazione la sessione e' chiusa: il primo accesso alla
     * collezione LAZY lancia LazyInitializationException. E' l'errore che
     * si vede nel controller o nella JSP con open-in-view=false.
     */
    @Test
    void pubblicazioniFuoriTransazione() {
        Opera opera = repo.findById(5).orElseThrow();

        assertThrows(LazyInitializationException.class, () -> opera.getPubblicazioni().size());
    }

    /*
     * Fetch join: tutte le opere con le loro pubblicazioni in una query.
     * Fuori transazione la collezione e' gia' caricata: nessuna eccezione.
     * 8000 opere, nessuna senza pubblicazioni, 9942 pubblicazioni in tutto.
     */
    @Test
    void findAllConPubblicazioni() {
        List<Opera> opere = repo.findAllConPubblicazioni();

        assertEquals(8000, opere.size());
        int totale = opere.stream().mapToInt(o -> o.getPubblicazioni().size()).sum();
        assertEquals(9942, totale);
    }

    /*
     * @EntityGraph: stesso effetto su una query derivata.
     * «cronache della pianura»: 4 opere, 6 pubblicazioni.
     */
    @Test
    void findByTitoloUniformeConEntityGraph() {
        List<Opera> opere = repo.findByTitoloUniformeContainingIgnoreCase("cronache della pianura");

        assertEquals(4, opere.size());
        int totale = opere.stream().mapToInt(o -> o.getPubblicazioni().size()).sum();
        assertEquals(6, totale);
    }

}
