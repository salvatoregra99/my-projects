package com.example.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/*
 * Entity sulla tabella TIPI_UTENTE (schema BIBLIOTECA, da default_schema).
 * Tabella di riferimento: pochi tipi, ciascuno con le proprie regole di
 * prestito (quanti prestiti contemporanei, per quanti giorni).
 *
 * Particolarita': la chiave primaria e' un codice testuale (CODICE_TIPO),
 * non un numero generato. Niente @GeneratedValue: il codice lo sceglie chi
 * inserisce la riga.
 *
 * Nessuna @OneToMany verso Utente: un tipo arriva a 1846 utenti (misura del
 * 2026-11-24). La lista degli utenti di un tipo si chiede al repository.
 */
@Entity
@Table(name = "TIPI_UTENTE")
@Getter
@Setter
@NoArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TipoUtente {

    @Id
    @EqualsAndHashCode.Include
    @Column(name = "CODICE_TIPO", length = 10)
    private String codiceTipo;

    @Column(name = "DESCRIZIONE", nullable = false, length = 60)
    private String descrizione;

    // SMALLINT nel database: Short in Java (con Integer, validate fallisce)
    // CHECK: maggiore di zero
    @Column(name = "MAX_PRESTITI", nullable = false)
    private Short maxPrestiti;

    // CHECK: maggiore di zero
    @Column(name = "GIORNI_PRESTITO", nullable = false)
    private Short giorniPrestito;

}
