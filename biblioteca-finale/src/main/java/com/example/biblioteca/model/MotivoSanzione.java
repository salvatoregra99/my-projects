package com.example.biblioteca.model;

/*
 * Valori ammessi per SANZIONI.MOTIVO, dal vincolo CHK_SANZIONI_MOTIVO:
 *   MOTIVO IN ('RITARDO', 'DANNEGGIAMENTO', 'SMARRIMENTO')
 */
public enum MotivoSanzione {
    RITARDO,
    DANNEGGIAMENTO,
    SMARRIMENTO
}
