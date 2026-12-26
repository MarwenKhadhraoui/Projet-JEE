package com.hotel.management.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "paquet_services",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_paquet_service",
                        columnNames = {"paquet_id", "service_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaquetService {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "paquet_id", nullable = false)
    private Paquet paquet;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_id", nullable = false)
    private ServiceHotel service;

    @Builder.Default
    @Column(nullable = false)
    private Integer quantite = 1;
}
