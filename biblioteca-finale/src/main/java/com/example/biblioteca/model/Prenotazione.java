package com.example.biblioteca.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/*
 * Entity sulla tabella PRENOTAZIONI (estensione del progetto): un utente
 * prenota una PUBBLICAZIONE (non un esemplare: gli va bene qualunque copia
 * di quell'edizione).
 *
 * Vincoli del database:
 *   CHK_PRENOTAZIONI_DATE   DATA_SCADENZA > DATA_RICHIESTA
 *   CHK_PRENOTAZIONI_STATO  STATO IN ('ATTIVA','EVASA','ANNULLATA','SCADUTA')
 */
@Entity
@Table(name = "PRENOTAZIONI")
@Getter
@Setter
@NoArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Prenotazione {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @Column(name = "ID_PRENOTAZIONE")
    private Integer idPrenotazione;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_PUBBLICAZIONE", nullable = false)
    @ToString.Exclude
    private Pubblicazione pubblicazione;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_UTENTE", nullable = false)
    @ToString.Exclude
    private Utente utente;

    @Column(name = "DATA_RICHIESTA", nullable = false)
    private LocalDate dataRichiesta;

    @Column(name = "DATA_SCADENZA", nullable = false)
    private LocalDate dataScadenza;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATO", nullable = false, length = 12)
    private StatoPrenotazione stato;

}
