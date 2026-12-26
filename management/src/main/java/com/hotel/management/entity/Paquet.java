package com.hotel.management.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
@Entity
@Table(name = "paquets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Paquet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nom;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal prix;

    @Builder.Default
    @Column(nullable = false)
    private Boolean actif = true;
}