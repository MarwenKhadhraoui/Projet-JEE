package com.hotel.management.dto.response;

import com.hotel.management.enums.EtatChambre;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChambreResponse {

    private Long id;

    private String numero;

    private Integer etage;

    private EtatChambre etat;

    private Long categorieId;

    private String categorieNom;

    private BigDecimal prixNuit;

    private Integer capacite;
}