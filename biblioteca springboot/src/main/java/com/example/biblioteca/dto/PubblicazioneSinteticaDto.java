package com.example.biblioteca.dto;

/*
 * Una riga della ricerca a catalogo: solo i dati per l'elenco.
 * L'editore e' il solo nome, non l'oggetto.
 */
public record PubblicazioneSinteticaDto(
        Integer id,
        String titolo,
        String editore,
        Short anno,
        String lingua) {
}
