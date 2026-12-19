package com.example.biblioteca.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/*
 * Entity sulla tabella PUBBLICAZIONI: un'edizione di un'opera (editore,
 * anno, ISBN). E' cio' che l'utente cerca a catalogo e prenota; non e' cio'
 * che si presta (si presta l'Esemplare).
 *
 * E' l'anello centrale della catena e mostra i due lati insieme:
 *   - lato PROPRIETARIO verso Opera ed Editore (@ManyToOne + @JoinColumn:
 *     qui sta la colonna della chiave esterna);
 *   - lato INVERSO verso Esemplare (@OneToMany(mappedBy)).
 *
 * Colonna non mappata: ID_TRADUTTORE, che rimanda ad AUTORI (tabella
 * esclusa dal progetto). E' nullable, quindi gli INSERT dell'applicazione
 * la lasciano a NULL; validate non segnala le colonne non mappate.
 */
@Entity
@Table(name = "PUBBLICAZIONI")
@Getter
@Setter
@NoArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Pubblicazione {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @Column(name = "ID_PUBBLICAZIONE")
    private Integer idPubblicazione;

    // Lato proprietario della relazione Opera 1-* Pubblicazione.
    // Il default di @ManyToOne e' EAGER: LAZY va scritto esplicitamente.
    // @ToString.Exclude: un proxy LAZY non inizializzato, stampato fuori
    // transazione, lancerebbe LazyInitializationException.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_OPERA", nullable = false)
    @ToString.Exclude
    private Opera opera;

    // Relazione unidirezionale: Editore non ha la lista delle pubblicazioni.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_EDITORE", nullable = false)
    @ToString.Exclude
    private Editore editore;

    @Column(name = "ISBN", length = 13)
    private String isbn;

    @Column(name = "TITOLO", nullable = false, length = 200)
    private String titolo;

    @Column(name = "ANNO_PUBBLICAZIONE", nullable = false)
    private Short annoPubblicazione;

    @Column(name = "LINGUA", length = 30)
    private String lingua;

    // CHECK: NULL oppure maggiore di zero
    @Column(name = "PAGINE")
    private Short pagine;

    // Lato inverso della relazione Pubblicazione 1-* Esemplare:
    // al massimo 3 esemplari per pubblicazione, media 2,0 (2026-11-24).
    @OneToMany(mappedBy = "pubblicazione")
    @OrderBy("codiceInventario")
    @ToString.Exclude
    private List<Esemplare> esemplari = new ArrayList<>();

}
