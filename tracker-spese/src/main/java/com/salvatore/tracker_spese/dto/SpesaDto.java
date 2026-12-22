package com.salvatore.tracker_spese.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.salvatore.tracker_spese.entity.Spesa;

// ! DTO: cosa esce verso il client

/**
 * Dati di una spesa restituiti al client.
 * Contiene la categoria come DTO annidato, così la risposta JSON
 * è completa senza dover caricare relazioni lazy fuori dalla transazione
 * (spring.jpa.open-in-view=false).
 */
public record SpesaDto(
                // Converte l'entity nel DTO e mette dentro anche CategoriaDto:
                // così il JSON della spesa è completo senza leggere relazioni lazy fuori dalla
                // transazione.
                Long id,
                String descrizione,
                BigDecimal importo,
                LocalDate data,
                CategoriaDto categoria) {

        /**
         * Converte un'entity Spesa nel suo DTO.
         * La categoria deve essere già caricata (il service la carica sempre).
         */
        public static SpesaDto da(Spesa spesa) {
                CategoriaDto categoria = spesa.getCategoria() == null
                                ? null
                                : CategoriaDto.da(spesa.getCategoria());
                return new SpesaDto(
                                spesa.getId(),
                                spesa.getDescrizione(),
                                spesa.getImporto(),
                                spesa.getData(),
                                categoria);
        }
}
