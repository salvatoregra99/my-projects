package com.salvatore.tracker_spese.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import com.salvatore.tracker_spese.entity.Categoria;
import com.salvatore.tracker_spese.entity.Spesa;

/**
 * Test di integrazione per SpesaRepository.
 * Come nel test delle categorie: solo lo strato JPA, database in-memory
 * e rollback automatico alla fine di ogni test.
 */
@DataJpaTest
class SpesaRepositoryTest {

    @Autowired
    private SpesaRepository spesaRepository;

    @Autowired
    private TestEntityManager entityManager;

    // ------------------------------------------------------------------
    // findByCategoriaId
    // ------------------------------------------------------------------

    @Test
    void findByCategoriaId_restituisceSoloLeSpeseDiQuellaCategoria() {
        // given
        Categoria cibo = entityManager.persistAndFlush(new Categoria("Cibo"));
        Categoria auto = entityManager.persistAndFlush(new Categoria("Auto"));

        entityManager.persist(new Spesa("Spesa settimanale", new BigDecimal("52.30"),
                LocalDate.of(2026, 12, 1), cibo));
        entityManager.persist(new Spesa("Pane", new BigDecimal("2.50"),
                LocalDate.of(2026, 12, 2), cibo));
        entityManager.persist(new Spesa("Pieno auto", new BigDecimal("45.50"),
                LocalDate.of(2026, 12, 3), auto));
        entityManager.flush();

        // when
        List<Spesa> risultato = spesaRepository.findByCategoriaId(cibo.getId());

        // then
        assertThat(risultato).hasSize(2);
        assertThat(risultato).extracting(Spesa::getDescrizione)
                .containsExactlyInAnyOrder("Spesa settimanale", "Pane");
        assertThat(risultato).allMatch(s -> s.getCategoria().getId().equals(cibo.getId()));
    }

    @Test
    void findByCategoriaId_quandoCategoriaSenzaSpese_restituisceListaVuota() {
        // given
        Categoria vuota = entityManager.persistAndFlush(new Categoria("Viaggi"));

        // when
        List<Spesa> risultato = spesaRepository.findByCategoriaId(vuota.getId());

        // then
        assertThat(risultato).isEmpty();
    }

    // ------------------------------------------------------------------
    // existsByCategoriaId
    // ------------------------------------------------------------------

    @Test
    void existsByCategoriaId_quandoCiSonoSpese_restituisceTrue() {
        // given
        Categoria cibo = entityManager.persistAndFlush(new Categoria("Cibo"));
        entityManager.persistAndFlush(new Spesa("Pizza", new BigDecimal("9.00"),
                LocalDate.of(2026, 12, 10), cibo));

        // when
        boolean esiste = spesaRepository.existsByCategoriaId(cibo.getId());

        // then
        assertThat(esiste).isTrue();
    }

    @Test
    void existsByCategoriaId_quandoNonCiSonoSpese_restituisceFalse() {
        // given
        Categoria viaggi = entityManager.persistAndFlush(new Categoria("Viaggi"));

        // when
        boolean esiste = spesaRepository.existsByCategoriaId(viaggi.getId());

        // then
        assertThat(esiste).isFalse();
    }

    // ------------------------------------------------------------------
    // Metodi ereditati da JpaRepository
    // ------------------------------------------------------------------

    @Test
    void save_assegnaIdEConservaITreCampiNumerici() {
        // given
        Categoria cibo = entityManager.persistAndFlush(new Categoria("Cibo"));
        Spesa nuova = new Spesa("Cena", new BigDecimal("30.00"),
                LocalDate.of(2026, 12, 20), cibo);

        // when
        Spesa salvata = spesaRepository.save(nuova);

        // then
        assertThat(salvata.getId()).isNotNull();

        Spesa ritrovata = entityManager.find(Spesa.class, salvata.getId());
        assertThat(ritrovata).isNotNull();
        assertThat(ritrovata.getDescrizione()).isEqualTo("Cena");
        // BigDecimal: confronto sul valore, non sull'istanza
        assertThat(ritrovata.getImporto()).isEqualByComparingTo("30.00");
        assertThat(ritrovata.getData()).isEqualTo(LocalDate.of(2026, 12, 20));
        assertThat(ritrovata.getCategoria().getId()).isEqualTo(cibo.getId());
    }

    @Test
    void findAll_restituisceTutteLeSpese() {
        // given
        Categoria cibo = entityManager.persistAndFlush(new Categoria("Cibo"));
        entityManager.persist(new Spesa("Pane", new BigDecimal("2.50"),
                LocalDate.of(2026, 12, 1), cibo));
        entityManager.persist(new Spesa("Latte", new BigDecimal("1.20"),
                LocalDate.of(2026, 12, 2), cibo));
        entityManager.flush();

        // when
        var tutte = spesaRepository.findAll();

        // then
        assertThat(tutte).hasSize(2);
        assertThat(tutte).extracting(Spesa::getDescrizione)
                .containsExactlyInAnyOrder("Pane", "Latte");
    }
}
