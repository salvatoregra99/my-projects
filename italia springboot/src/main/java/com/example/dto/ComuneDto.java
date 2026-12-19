package com.example.dto;

/*
 * Dettaglio di un comune, come lo vede chi chiama l'API: al posto delle
 * foreign key numeriche (idProvincia, idRegione) porta provincia e regione
 * annidate, con il nome. Il capoluogo e' un sì/no, non un intero 0/1.
 *
 * Non contiene riferimenti alle entity: solo tipi semplici e altri DTO.
 * La composizione si fa nel service (ComuniService.findComuneDtoById).
 */
public record ComuneDto(
        Integer id,
        String nome,
        String codiceCatastale,
        boolean capoluogo,
        ProvinciaRef provincia,
        RegioneRef regione) {
}
