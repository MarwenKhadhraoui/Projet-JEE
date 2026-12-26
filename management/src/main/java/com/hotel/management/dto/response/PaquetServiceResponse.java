package com.hotel.management.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaquetServiceResponse {

    private Long id;

    private Long serviceId;

    private String serviceNom;

    private BigDecimal prixUnitaire;

    private Integer quantite;

    private BigDecimal sousTotal;

    private Boolean actif;
}