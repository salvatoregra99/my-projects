package com.salvatore.tracker_spese.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.salvatore.tracker_spese.entity.Categoria;
import com.salvatore.tracker_spese.exception.ConflictException;
import com.salvatore.tracker_spese.exception.NotFoundException;
import com.salvatore.tracker_spese.repository.CategoriaRepository;

/**
 * Logica di business per le categorie di spesa.
 * Il controller chiamerà questa classe; il service applica le regole
 * e usa il repository per leggere/scrivere sul database.
 */

// * Il service è il 'cervello' dell'applicazione: decide cosa è valido, chiama
// * i repository e lancia eccezioni quando una regola viene violata.
@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    // Constructor injection: Spring passa il repository da solo.
    // Il campo è final, quindi la classe non può esistere in uno stato incompleto.
    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    // readOnly = true: transazione di sola lettura, più leggera e senza modifiche
    // accidentali
    @Transactional(readOnly = true)
    public List<Categoria> trovaTutte() {
        return categoriaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Categoria trovaPerId(Long id) {
        // orElseThrow: se l'Optional è vuoto lancia l'eccezione (poi diventerà 404)
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Categoria con id " + id + " non trovata"));
    }

    @Transactional
    public Categoria crea(String nome) {
        // Regola: il nome deve essere unico
        if (categoriaRepository.existsByNome(nome)) {
            throw new ConflictException("Esiste già una categoria con nome '" + nome + "'");
        }
        return categoriaRepository.save(new Categoria(nome));
    }

    @Transactional
    public Categoria aggiorna(Long id, String nuovoNome) {
        Categoria categoria = trovaPerId(id);

        // Conflitto solo se il nome appartiene a una categoria DIVERSA da questa.
        // Se l'utente rinvia lo stesso nome che ha già, non è un errore.
        categoriaRepository.findByNome(nuovoNome)
                .filter(altra -> !altra.getId().equals(id)) // filter: va avanti solo se è un'ALTRA categoria (id
                                                            // diverso da questa).

                .ifPresent(altra -> { // ifPresent: se esiste davvero un'altra categoria con lo stesso nome, 409
                                      // Conflict.
                    throw new ConflictException("Esiste già una categoria con nome '" + nuovoNome + "'");
                });

        categoria.setNome(nuovoNome);
        // Entity gestita dentro la transazione: Hibernate salva la modifica al commit.
        // Il save() esplicito rende comunque chiaro l'intento.
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public void elimina(Long id) {
        Categoria categoria = trovaPerId(id);
        // TODO: quando esisterà Spesa, lanciare ConflictException se la categoria ha
        // spese associate
        categoriaRepository.delete(categoria);
    }
}