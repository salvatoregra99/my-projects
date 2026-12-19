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
 * Entity sulla tabella COMUNI. Annotazioni Lombok come in Regione.
 * Regione e provincia sono foreign key tenute come numeri (entity piatte,
 * giorni 1-2): nessuna relazione JPA.
 */
@Entity
@Table(name = "COMUNI")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Comune {

    @Id
    @EqualsAndHashCode.Include
    @Column(name = "ID")
    private Integer id;

    // FK verso REGIONI, ridondante: la regione si ricava anche dalla provincia
    @Column(name = "ID_REGIONE", nullable = false)
    private Integer idRegione;

    // FK verso PROVINCE
    @Column(name = "ID_PROVINCIA", nullable = false)
    private Integer idProvincia;

    @Column(name = "NOME", nullable = false, length = 100)
    private String nome;

    // 1 se capoluogo di provincia, 0 altrimenti; la colonna ammette NULL,
    // per questo Integer e non int
    @Column(name = "CAPOLUOGO_PROVINCIA")
    private Integer capoluogoProvincia;

    @Column(name = "CODICE_CATASTALE", nullable = false, length = 10)
    private String codiceCatastale;

    @Column(name = "LATITUDINE", nullable = false, precision = 9, scale = 6)
    private BigDecimal latitudine;

    @Column(name = "LONGITUDINE", nullable = false, precision = 9, scale = 6)
    private BigDecimal longitudine;

}
