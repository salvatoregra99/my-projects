package com.example.biblioteca.model;

/*
 * Valori ammessi per ESEMPLARI.CONSERVAZIONE, dal vincolo CHK_ESEMPLARI_CONS:
 *   CONSERVAZIONE IN ('BUONO', 'DANNEGGIATO', 'RITIRATO')
 * I nomi delle costanti devono coincidere, lettera per lettera, con i valori
 * del CHECK: con @Enumerated(EnumType.STRING) JPA scrive e legge il nome.
 */
public enum StatoConservazione {
    BUONO,
    DANNEGGIATO,
    RITIRATO
}
