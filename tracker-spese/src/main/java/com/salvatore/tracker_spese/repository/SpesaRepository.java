package com.salvatore.tracker_spese.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.salvatore.tracker_spese.entity.Spesa;

/**
 * Accesso ai dati della tabella "spesa".
 * L'implementazione la genera Spring Data a runtime.
 * JpaRepository<Spesa, Long> = entity gestita + tipo della chiave primaria.
 */

// ! I metodi base (save, findAll, findById, delete, existsById) arrivano già
// pronti da JpaRepository.

public interface SpesaRepository extends JpaRepository<Spesa, Long> {

    // La categoria sulla Spesa è LAZY e open-in-view è disattivato:
    // senza EntityGraph il DTO proverebbe a leggere la categoria fuori
    // dalla transazione (LazyInitializationException).
    @Override         // ? L'overriding riscrive nella sottoclasse un metodo del padre con la stessa firma
    @EntityGraph(attributePaths = "categoria")
    List<Spesa> findAll();

    // @EntityGraph fa una JOIN e porta la categoria insieme alla spesa.
    // Senza questo, convertire la spesa in DTO dà LazyInitializationException.
    @Override
    @EntityGraph(attributePaths = "categoria")
    Optional<Spesa> findById(Long id);

    // Query derivata: SELECT ... FROM spesa WHERE categoria_id = ?
    @EntityGraph(attributePaths = "categoria")
    List<Spesa> findByCategoriaId(Long categoriaId);

    // SELECT COUNT(*) > 0 ... WHERE categoria_id = ?
    // Serve al service per capire se una categoria ha spese associate
    boolean existsByCategoriaId(Long categoriaId);
}
