package com.hotel.management.entity;

import com.hotel.management.enums.StatutFacture;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "factures")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Facture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String numero;

    @CreationTimestamp
    @Column(name = "date_emission",
            nullable = false,
            updatable = false)
    private LocalDateTime dateEmission;

    @Column(name = "date_paiement")
    private LocalDateTime datePaiement;

    @Column(name = "montant_total",
            nullable = false,
            precision = 12,
            scale = 3)
    private BigDecimal montantTotal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatutFacture statut = StatutFacture.NON_PAYEE;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sejour_id",
            nullable = false,
            unique = true)
    private Sejour sejour;

    @OneToMany(
            mappedBy = "facture",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE},
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<LigneFacture> lignes = new ArrayList<>();

    public void ajouterLigne(LigneFacture ligne) {
        lignes.add(ligne);
        ligne.setFacture(this);
    }
}