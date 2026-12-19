package com.example.biblioteca.dto;

import java.util.List;

import org.springframework.data.domain.Page;

/*
 * Una pagina di risultati, nella forma attesa dal client
 * (CONTRATTO-API.md par. 1.1).
 *
 *   contenuto     le righe della pagina
 *   pagina        numero della pagina, da 0
 *   dimensione    righe richieste per pagina
 *   totaleRighe   righe totali, su tutte le pagine
 *   totalePagine  numero totale delle pagine
 */
public record PaginaDto<T>(
        List<T> contenuto,
        int pagina,
        int dimensione,
        long totaleRighe,
        int totalePagine) {

    /*
     * Costruisce il DTO da una Page di Spring Data gia' convertita in DTO.
     */
    public static <T> PaginaDto<T> da(Page<T> page) {
        return new PaginaDto<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}
