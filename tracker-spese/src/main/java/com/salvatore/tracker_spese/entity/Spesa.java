package com.salvatore.tracker_spese.entity;

import java.math.BigDecimal;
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

// ! Rappresenta una tabella del database: ogni oggetto corrisponde a una riga

/**
 * Spesa registrata dall'utente (es. "Pieno auto" 45,50 € il 2026-12-01).
 * Viene mappata sulla tabella "spesa" del database.
 */
@Entity
@Table(name = "spesa")
public class Spesa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Descrizione facoltativa, lunga al massimo 255 caratteri
    @Column(length = 255)
    private String descrizione;

    // Importo obbligatorio: BigDecimal evita errori di arrotondamento dei double.
    // precision = 10 cifre totali, scale = 2 decimali (es. 12345678.90)
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal importo; // BigDecimal per l'importo: evita gli errori di arrotondamento dei double

    // Data della spesa: solo giorno, mese e anno
    @Column(nullable = false)
    private LocalDate data; // LocalDate per la data: solo giorno, mese, anno

    // Molte spese possono appartenere alla stessa categoria.
    // Una categoria non può essere eliminata se ha spese: il service lo controlla.
    // LAZY: la categoria si carica solo quando serve, quindi la query della spesa è
    // più leggera.
    @ManyToOne(fetch = FetchType.LAZY, optional = false) // ! @ManyToOne: molte spese appartengono a una sola categoria.
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    // Costruttore vuoto richiesto da JPA
    protected Spesa() {
    }

    public Spesa(String descrizione, BigDecimal importo, LocalDate data, Categoria categoria) {
        this.descrizione = descrizione;
        this.importo = importo;
        this.data = data;
        this.categoria = categoria;
    }

    public Long getId() {
        return id;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }

    public BigDecimal getImporto() {
        return importo;
    }

    public void setImporto(BigDecimal importo) {
        this.importo = importo;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }
}
