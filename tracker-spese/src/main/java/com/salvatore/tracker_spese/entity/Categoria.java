package com.salvatore.tracker_spese.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// ! Rappresenta una tabella del database: ogni oggetto corrisponde a una riga
/**
 * Categoria di spesa (es. Affitto, Carburante, Cibo).
 * Viene mappata sulla tabella "categoria" del database.
 */
@Entity // @Entity dice a JPA che questa classe è una tabella
@Table(name = "categoria") // @Table(name = "categoria") le dà il nome esatto.
public class Categoria {

    // Chiave primaria: con IDENTITY il valore lo genera il database
    // (auto-increment)
    @Id // @Id segna la chiave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY) // @GeneratedValue(strategy = IDENTITY) significa che l'id lo
                                                        // genera il database in automatico
    private Long id;

    // Nome obbligatorio, unico e lungo al massimo 50 caratteri.
    // unique = true crea un vincolo UNIQUE a livello di database.
    @Column(nullable = false, unique = true, length = 50)
    private String nome;

    // Costruttore vuoto richiesto da JPA, che istanzia l'entity tramite reflection.
    // È protected perché nel codice applicativo non deve essere usato direttamente.
    protected Categoria() {
    }

    // Costruttore da usare nel codice: l'id non si passa, lo assegna il database
    public Categoria(String nome) {
        this.nome = nome;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}