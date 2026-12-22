package com.salvatore.tracker_spese.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.salvatore.tracker_spese.entity.Categoria;
import com.salvatore.tracker_spese.entity.Spesa;
import com.salvatore.tracker_spese.exception.NotFoundException;
import com.salvatore.tracker_spese.repository.CategoriaRepository;
import com.salvatore.tracker_spese.repository.SpesaRepository;

/**
 * Logica di business per le spese.
 * Il controller chiama questa classe; il service applica le regole
 * e usa i repository per leggere/scrivere sul database.
 */

// * Il service è il 'cervello' dell'applicazione: decide cosa è valido, chiama
// * i repository e lancia eccezioni quando una regola viene violata.

@Service
public class SpesaService {

    private final SpesaRepository spesaRepository;
    private final CategoriaRepository categoriaRepository;

    // Constructor injection: Spring passa i due repository da solo
    public SpesaService(SpesaRepository spesaRepository, CategoriaRepository categoriaRepository) {
        this.spesaRepository = spesaRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<Spesa> trovaTutte() {
        return spesaRepository.findAll();
    }

    // findById restituisce un Optional: se è vuoto, la lambda lancia
    // NotFoundException
    @Transactional(readOnly = true)
    public Spesa trovaPerId(Long id) {
        return spesaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Spesa con id " + id + " non trovata")); /*
                                                                                                   * orElseThrow(...):
                                                                                                   * findById
                                                                                                   * restituisce un
                                                                                                   * Optional. Se è
                                                                                                   * vuoto, la lambda
                                                                                                   * lancia
                                                                                                   * NotFoundException
                                                                                                   */
    }

    // Prima controllo che la categoria esista: se no è 404, non una lista vuota.
    @Transactional(readOnly = true)
    public List<Spesa> trovaPerCategoria(Long categoriaId) {
        // Se la categoria non esiste l'errore giusto è 404, non una lista vuota
        if (!categoriaRepository.existsById(categoriaId)) {
            throw new NotFoundException("Categoria con id " + categoriaId + " non trovata");
        }
        return spesaRepository.findByCategoriaId(categoriaId);
    }

    @Transactional
    public Spesa crea(String descrizione, BigDecimal importo, LocalDate data, Long categoriaId) {
        Categoria categoria = caricaCategoria(categoriaId);
        return spesaRepository.save(new Spesa(descrizione, importo, data, categoria));
    }

    @Transactional
    public Spesa aggiorna(Long id, String descrizione, BigDecimal importo, LocalDate data, Long categoriaId) {
        Spesa spesa = trovaPerId(id);
        Categoria categoria = caricaCategoria(categoriaId);

        spesa.setDescrizione(descrizione);
        spesa.setImporto(importo);
        spesa.setData(data);
        spesa.setCategoria(categoria);

        // Entity gestita dentro la transazione: Hibernate salva al commit.
        // Il save() esplicito rende chiaro l'intento.
        return spesaRepository.save(spesa);
    }

    @Transactional
    public void elimina(Long id) {
        Spesa spesa = trovaPerId(id);
        spesaRepository.delete(spesa);
    }

    // Metodo privato di supporto: evita di ripetere lo stesso controllo due volte
    private Categoria caricaCategoria(Long categoriaId) {
        return categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new NotFoundException("Categoria con id " + categoriaId + " non trovata"));
    }
}
