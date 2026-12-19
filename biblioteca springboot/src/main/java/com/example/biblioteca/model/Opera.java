package com.example.biblioteca.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/*
 * Entity sulla tabella OPERE: l'opera intellettuale ("I promessi sposi"),
 * indipendente dalle sue edizioni.
 *
 *   Opera  1 ---- *  Pubblicazione  1 ---- *  Esemplare
 *   (il testo)       (un'edizione)            (una copia sullo scaffale)
 *
 * Lato INVERSO della relazione con Pubblicazione: la chiave esterna
 * ID_OPERA sta in PUBBLICAZIONI, quindi il lato proprietario e'
 * Pubblicazione.opera. Qui mappedBy dice soltanto "la relazione e' gia'
 * mappata dal campo opera di Pubblicazione": questa collezione non scrive
 * nulla nel database.
 *
 * Collezione mappata perche' piccola e limitata: al massimo 2 pubblicazioni
 * per opera, media 1,2 (misura del 2026-11-24).
 */
@Entity
@Table(name = "OPERE")
@Getter
@Setter
@NoArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Opera {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @Column(name = "ID_OPERA")
    private Integer idOpera;

    @Column(name = "TITOLO_UNIFORME", nullable = false, length = 200)
    private String titoloUniforme;

    @Column(name = "ANNO_PRIMA_PUBBLICAZIONE")
    private Short annoPrimaPubblicazione;

    @Column(name = "LINGUA_ORIGINALE", length = 30)
    private String linguaOriginale;

    // Chiave esterna "piatta" verso CLASSIFICAZIONE (tabella esclusa dal
    // progetto): un numero, nessuna relazione JPA. Senza l'entity
    // collegata non si puo' scrivere una @ManyToOne.
    @Column(name = "ID_CLASSIFICAZIONE", nullable = false)
    private Integer idClassificazione;

    // Lato inverso. FetchType.LAZY e' gia' il default delle @OneToMany.
    // Niente cascade ne' orphanRemoval: le pubblicazioni esistono gia' e non
    // nascono ne' muoiono con l'opera.
    // @ToString.Exclude: altrimenti toString() di Opera stampa le
    // pubblicazioni, il cui toString() stampa l'opera... ricorsione infinita
    // (e, fuori transazione, LazyInitializationException).
    @OneToMany(mappedBy = "opera")
    @OrderBy("annoPubblicazione")
    @ToString.Exclude
    private List<Pubblicazione> pubblicazioni = new ArrayList<>();

}
