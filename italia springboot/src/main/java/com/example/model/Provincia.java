package com.example.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/*
 * Entity sulla tabella PROVINCE. Annotazioni Lombok come in Regione.
 * La regione e' una foreign key tenuta come numero (entity piatte, giorni 1-2):
 * nessuna relazione JPA.
 */
@Entity
@Table(name = "PROVINCE")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Provincia {

    @Id
    @EqualsAndHashCode.Include
    @Column(name = "ID")
    private Integer id;

    // FK verso REGIONI
    @Column(name = "ID_REGIONE", nullable = false)
    private Integer idRegione;

    // NULL per le province che non sono citta' metropolitane
    @Column(name = "CODICE_CITTA_METROPOLITANA")
    private Integer codiceCittaMetropolitana;

    @Column(name = "NOME", nullable = false, length = 100)
    private String nome;

    @Column(name = "SIGLA_AUTOMOBILISTICA", nullable = false, length = 2)
    private String siglaAutomobilistica;

    @Column(name = "LATITUDINE", nullable = false, precision = 9, scale = 6)
    private BigDecimal latitudine;

    @Column(name = "LONGITUDINE", nullable = false, precision = 9, scale = 6)
    private BigDecimal longitudine;

}
