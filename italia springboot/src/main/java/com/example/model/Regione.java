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
 * Entity sulla tabella REGIONI. Lombok genera in compilazione:
 *   getter e setter, il costruttore vuoto (obbligatorio per JPA), quello con
 *   tutti i campi, toString, ed equals/hashCode sul solo id.
 * Non si usa @Data: il suo equals confronta tutti i campi, e per un'entity
 * l'identita' e' la chiave.
 */
@Entity
@Table(name = "REGIONI")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Regione {

    @Id
    @EqualsAndHashCode.Include
    @Column(name = "ID")
    private Integer id;

    @Column(name = "NOME", nullable = false, length = 100)
    private String nome;

    @Column(name = "LATITUDINE", nullable = false, precision = 9, scale = 6)
    private BigDecimal latitudine;

    @Column(name = "LONGITUDINE", nullable = false, precision = 9, scale = 6)
    private BigDecimal longitudine;

}
