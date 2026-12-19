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
 * Entity sulla tabella PRESTITI: un esemplare dato a un utente, dalla data
 * del prestito alla restituzione. Prestito aperto = DATA_RESTITUZIONE NULL.
 *
 * Vincoli del database che il service deve conoscere (e anticipare, per
 * dare un errore chiaro invece di una DataIntegrityViolationException):
 *   CHK_PRESTITI_SCADENZA  DATA_SCADENZA > DATA_PRESTITO
 *   CHK_PRESTITI_RIENTRO   DATA_RESTITUZIONE NULL oppure >= DATA_PRESTITO
 *   UQ_PRESTITI_APERTI     unicita' su ESEMPLARE_APERTO: un esemplare non
 *                          puo' avere due prestiti aperti
 */
@Entity
@Table(name = "PRESTITI")
@Getter
@Setter
@NoArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Prestito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @Column(name = "ID_PRESTITO")
    private Integer idPrestito;

    // Due @ManyToOne unidirezionali: ne' Esemplare ne' Utente hanno la
    // lista dei prestiti.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_ESEMPLARE", nullable = false)
    @ToString.Exclude
    private Esemplare esemplare;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_UTENTE", nullable = false)
    @ToString.Exclude
    private Utente utente;

    @Column(name = "DATA_PRESTITO", nullable = false)
    private LocalDate dataPrestito;

    @Column(name = "DATA_SCADENZA", nullable = false)
    private LocalDate dataScadenza;

    // NULL finche' il prestito e' aperto
    @Column(name = "DATA_RESTITUZIONE")
    private LocalDate dataRestituzione;

    // Colonna GENERATA dal database (GENERATED ALWAYS AS):
    //   CASEWHEN(DATA_RESTITUZIONE IS NULL, ID_ESEMPLARE, NULL)
    // Vale l'id dell'esemplare se il prestito e' aperto, NULL se chiuso; il
    // vincolo UNIQUE su di essa impedisce due prestiti aperti sullo stesso
    // esemplare (i NULL non collidono fra loro).
    // insertable/updatable = false: Hibernate non la scrive mai, perche' il
    // database rifiuterebbe un valore esplicito. La legge soltanto.
    // Attenzione: dopo persist() il campo resta null finche' l'entity non
    // viene riletta (refresh o nuova query).
    @Column(name = "ESEMPLARE_APERTO", insertable = false, updatable = false)
    private Integer esemplareAperto;

}
