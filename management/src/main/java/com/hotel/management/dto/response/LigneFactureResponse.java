package com.hotel.management.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LigneFactureResponse {

    private Long id;

    private String designation;

    private Integer quantite;

    private BigDecimal prixUnitaire;

    private BigDecimal sousTotal;
}