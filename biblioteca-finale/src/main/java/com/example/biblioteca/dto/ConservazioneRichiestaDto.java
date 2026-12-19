package com.example.biblioteca.dto;

import com.example.biblioteca.model.StatoConservazione;

import jakarta.validation.constraints.NotNull;

/*
 * Nuovo stato di conservazione di una copia. RITIRATO equivale al ritiro.
 */
public record ConservazioneRichiestaDto(
        @NotNull(message = "Lo stato di conservazione è obbligatorio") StatoConservazione conservazione) {
}
