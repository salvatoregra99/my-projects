package com.example.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/*
 * Entity sulla tabella EDITORI. Entity piatta: nessuna relazione.
 *
 * Nessuna @OneToMany verso Pubblicazione: un editore ha in media 66
 * pubblicazioni (misura del 2026-11-24), una lista da paginare con una query
 * del repository, non da caricare dentro l'entity.
 */
@Entity
@Table(name = "EDITORI")
@Getter
@Setter
@NoArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Editore {

    // colonna IDENTITY: il valore lo assegna il database all'INSERT
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @Column(name = "ID_EDITORE")
    private Integer idEditore;

    @Column(name = "NOME", nullable = false, length = 100)
    private String nome;

    @Column(name = "CITTA", length = 60)
    private String citta;

    @Column(name = "PAESE", length = 40)
    private String paese;

}
