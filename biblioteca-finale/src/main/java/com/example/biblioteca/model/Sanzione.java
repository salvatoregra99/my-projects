package com.example.biblioteca.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
 * Entity sulla tabella SANZIONI (estensione del progetto): la multa legata
 * a un prestito, pagata o da pagare (DATA_PAGAMENTO NULL).
 *
 * Vincoli del database:
 *   CHK_SANZIONI_IMPORTO  IMPORTO > 0
 *   CHK_SANZIONI_MOTIVO   MOTIVO IN ('RITARDO','DANNEGGIAMENTO','SMARRIMENTO')
 *   CHK_SANZIONI_PAGAM    DATA_PAGAMENTO NULL oppure >= DATA_EMISSIONE
 */
@Entity
@Table(name = "SANZIONI")
@Getter
@Setter
@NoArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Sanzione {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @Column(name = "ID_SANZIONE")
    private Integer idSanzione;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_PRESTITO", nullable = false)
    @ToString.Exclude
    private Prestito prestito;

    // DECIMAL(8,2): BigDecimal, mai double per gli importi
    // (0.1 + 0.2 in double non fa 0.3)
    @Column(name = "IMPORTO", nullable = false, precision = 8, scale = 2)
    private BigDecimal importo;

    @Enumerated(EnumType.STRING)
    @Column(name = "MOTIVO", nullable = false, length = 20)
    private MotivoSanzione motivo;

    @Column(name = "DATA_EMISSIONE", nullable = false)
    private LocalDate dataEmissione;

    // NULL finche' la sanzione non e' pagata
    @Column(name = "DATA_PAGAMENTO")
    private LocalDate dataPagamento;

}
