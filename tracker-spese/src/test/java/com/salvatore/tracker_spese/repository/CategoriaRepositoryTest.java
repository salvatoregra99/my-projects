package com.salvatore.tracker_spese.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import com.salvatore.tracker_spese.entity.Categoria;

/**
 * Test di integrazione per CategoriaRepository.
 *
 * @DataJpaTest:
 *               - Avvia solo lo strato JPA (EntityManager, Repository,
 *               transazioni)
 *               - Usa un database in-memory (H2 di default)
 *               - Ogni test gira in una transazione che viene fatta rollback
 *               alla fine
 *               → i dati non sporcano gli altri test
 */
@DataJpaTest
class CategoriaRepositoryTest {

    @Autowired
    private CategoriaRepository categoriaRepository;

    /**
     * TestEntityManager è utile per preparare i dati
     * senza passare dal repository (evita di testare il repository con se stesso).
     */
    @Autowired
    private TestEntityManager entityManager;

    // ------------------------------------------------------------------
    // findByNome
    // ------------------------------------------------------------------

    @Test
    void findByNome_quandoEsiste_restituisceCategoria() {
        // given
        Categoria salvata = entityManager.persistAndFlush(new Categoria("Affitto"));

        // when
        Optional<Categoria> risultato = categoriaRepository.findByNome("Affitto");

        // then
        assertThat(risultato).isPresent();
        assertThat(risultato.get().getId()).isEqualTo(salvata.getId());
        assertThat(risultato.get().getNome()).isEqualTo("Affitto");
    }

    @Test
    void findByNome_quandoNonEsiste_restituisceEmpty() {
        // when
        Optional<Categoria> risultato = categoriaRepository.findByNome("Inesistente");

        // then
        assertThat(risultato).isEmpty();
    }

    // ------------------------------------------------------------------
    // existsByNome
    // ------------------------------------------------------------------

    @Test
    void existsByNome_quandoEsiste_restituisceTrue() {
        // given
        entityManager.persistAndFlush(new Categoria("Cibo"));

        // when
        boolean esiste = categoriaRepository.existsByNome("Cibo");

        // then
        assertThat(esiste).isTrue();
    }

    @Test
    void existsByNome_quandoNonEsiste_restituisceFalse() {
        // when
        boolean esiste = categoriaRepository.existsByNome("Viaggi");

        // then
        assertThat(esiste).isFalse();
    }

    // ------------------------------------------------------------------
    // Metodi ereditati da JpaRepository (controllo base)
    // ------------------------------------------------------------------

    @Test
    void save_assegnaIdEPermetteDiRitrovare() {
        // given
        Categoria nuova = new Categoria("Carburante");

        // when
        Categoria salvata = categoriaRepository.save(nuova);

        // then
        assertThat(salvata.getId()).isNotNull();

        Categoria ritrovata = entityManager.find(Categoria.class, salvata.getId());
        assertThat(ritrovata).isNotNull();
        assertThat(ritrovata.getNome()).isEqualTo("Carburante");
    }

    @Test
    void findAll_restituisceTutteLeCategorie() {
        // given
        entityManager.persist(new Categoria("Affitto"));
        entityManager.persist(new Categoria("Cibo"));
        entityManager.flush();

        // when
        var tutte = categoriaRepository.findAll();

        // then
        assertThat(tutte).hasSize(2);
        assertThat(tutte).extracting(Categoria::getNome)
                .containsExactlyInAnyOrder("Affitto", "Cibo");
    }
}