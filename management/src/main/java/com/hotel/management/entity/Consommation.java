package com.hotel.management.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "consommations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Check(constraints = """
    (quantite > 0)
    AND (prix_unitaire >= 0)
    AND (
        (service_id IS NOT NULL AND paquet_id IS NULL)
        OR
        (service_id IS NULL AND paquet_id IS NOT NULL)
    )
    """)
public class Consommation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreationTimestamp
    @Column(name = "date_consommation",
            nullable = false,
            updatable = false)
    private LocalDateTime dateConsommation;

    @Builder.Default
    @Column(nullable = false)
    private Integer quantite = 1;

    @Column(name = "prix_unitaire",
            nullable = false,
            precision = 12,
            scale = 3)
    private BigDecimal prixUnitaire;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sejour_id", nullable = false)
    private Sejour sejour;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id")
    private ServiceHotel service;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paquet_id")
    private Paquet paquet;
}