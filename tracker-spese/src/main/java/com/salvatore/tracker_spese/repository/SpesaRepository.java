package com.salvatore.tracker_spese.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.salvatore.tracker_spese.entity.Spesa;

/**
 * Accesso ai dati della tabella "spesa".
 * L'implementazione la genera Spring Data a runtime.
 * JpaRepository<Spesa, Long> = entity gestita + tipo della chiave primaria.
 */
public interface SpesaRepository extends JpaRepository<Spesa, Long> {

    // Query derivata: SELECT ... FROM spesa WHERE categoria_id = ?
    List<Spesa> findByCategoriaId(Long categoriaId);

    // SELECT COUNT(*) > 0 ... WHERE categoria_id = ?
    // Serve al service per capire se una categoria ha spese associate
    boolean existsByCategoriaId(Long categoriaId);
}
