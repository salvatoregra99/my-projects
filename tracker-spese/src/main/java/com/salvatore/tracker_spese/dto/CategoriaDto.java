package com.salvatore.tracker_spese.dto;

import com.salvatore.tracker_spese.entity.Categoria;

// ! DTO: cosa esce verso il client
/**
 * Dati di una categoria che viaggiano tra controller e client.
 * È un record: campi immutabili, costruttore e getter generati da Java.
 * Si usa al posto dell'entity per non esporre direttamente il modello JPA.
 */
public record CategoriaDto(Long id, String nome) {

    /**
     * Converte un'entity Categoria nel suo DTO.
     */
    public static CategoriaDto da(Categoria categoria) {
        return new CategoriaDto(categoria.getId(), categoria.getNome());
    }
}
