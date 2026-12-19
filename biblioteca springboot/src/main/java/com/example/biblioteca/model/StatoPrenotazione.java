package com.example.biblioteca.model;

/*
 * Valori ammessi per PRENOTAZIONI.STATO, dal vincolo CHK_PRENOTAZIONI_STATO:
 *   STATO IN ('ATTIVA', 'EVASA', 'ANNULLATA', 'SCADUTA')
 */
public enum StatoPrenotazione {
    ATTIVA,
    EVASA,
    ANNULLATA,
    SCADUTA
}
