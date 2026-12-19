package com.example.biblioteca.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
 * Entity sulla tabella UTENTI: l'iscritto alla biblioteca.
 *
 * Una sola relazione, @ManyToOne verso TipoUtente, la cui chiave e' una
 * stringa: la @JoinColumn non cambia, cambia solo il tipo della colonna.
 *
 * Nessuna @OneToMany verso Prestito: fino a 65 prestiti per utente, media
 * 39,6 (misura del 2026-11-24). Lo storico si pagina dal repository.
 */
@Entity
@Table(name = "UTENTI")
@Getter
@Setter
@NoArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Utente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @Column(name = "ID_UTENTE")
    private Integer idUtente;

    @Column(name = "COGNOME", nullable = false, length = 60)
    private String cognome;

    @Column(name = "NOME", nullable = false, length = 60)
    private String nome;

    @Column(name = "EMAIL", nullable = false, length = 120)
    private String email;

    // FK verso TIPI_UTENTE.CODICE_TIPO (VARCHAR(10))
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "CODICE_TIPO", nullable = false)
    @ToString.Exclude
    private TipoUtente tipo;

    @Column(name = "DATA_ISCRIZIONE", nullable = false)
    private LocalDate dataIscrizione;

    // CHECK: successiva a DATA_ISCRIZIONE
    @Column(name = "SCADENZA_TESSERA", nullable = false)
    private LocalDate scadenzaTessera;

}
