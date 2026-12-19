package com.example.dto;

/*
 * Dettaglio di una provincia: id, nome, sigla e la regione annidata al
 * posto della foreign key numerica idRegione.
 *
 * Differenza con ProvinciaRef: ProvinciaRef e' il riferimento breve usato
 * dentro un altro DTO (ComuneDto), ProvinciaDto e' la provincia come
 * risorsa a se', restituita da /api/province.
 */
public record ProvinciaDto(
        Integer id,
        String nome,
        String sigla,
        RegioneRef regione) {
}
