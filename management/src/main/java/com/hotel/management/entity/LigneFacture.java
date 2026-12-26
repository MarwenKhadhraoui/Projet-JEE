package com.hotel.management.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "lignes_facture")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LigneFacture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String designation;

    @Column(nullable = false)
    private Integer quantite;

    @Column(name = "prix_unitaire",
            nullable = false,
            precision = 12,
            scale = 3)
    private BigDecimal prixUnitaire;

    @Column(name = "sous_total",
            nullable = false,
            precision = 12,
            scale = 3)
    private BigDecimal sousTotal;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "facture_id", nullable = false)
    private Facture facture;
}