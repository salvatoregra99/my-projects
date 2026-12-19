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
 * Entity sulla tabella ESEMPLARI: la copia fisica, con il suo codice
 * d'inventario e la collocazione. E' l'oggetto del prestito.
 *
 * Nessuna @OneToMany verso Prestito: lo storico dei prestiti di un esemplare
 * cresce senza limite (oggi fino a 13, media 6,5; misura del 2026-11-24).
 * Il prestito aperto o lo storico si chiedono al repository dei prestiti.
 */
@Entity
@Table(name = "ESEMPLARI")
@Getter
@Setter
@NoArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Esemplare {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @Column(name = "ID_ESEMPLARE")
    private Integer idEsemplare;

    // Lato proprietario della relazione Pubblicazione 1-* Esemplare:
    // il nome del campo, "pubblicazione", e' quello citato da
    // @OneToMany(mappedBy = "pubblicazione") in Pubblicazione.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_PUBBLICAZIONE", nullable = false)
    @ToString.Exclude
    private Pubblicazione pubblicazione;

    @Column(name = "CODICE_INVENTARIO", nullable = false, length = 20)
    private String codiceInventario;

    @Column(name = "COLLOCAZIONE", length = 30)
    private String collocazione;

    // DATE nel database: LocalDate in Java (niente java.util.Date)
    @Column(name = "DATA_ACQUISTO")
    private LocalDate dataAcquisto;

    // STRING: nel database va il nome della costante ('BUONO'...).
    // Mai ORDINAL (0, 1, 2): la colonna e' VARCHAR e il CHECK vuole i nomi.
    // Il DEFAULT 'BUONO' della colonna non vale per gli INSERT di Hibernate,
    // che scrivono sempre la colonna: il valore iniziale si mette qui.
    @Enumerated(EnumType.STRING)
    @Column(name = "CONSERVAZIONE", nullable = false, length = 12)
    private StatoConservazione conservazione = StatoConservazione.BUONO;

}
