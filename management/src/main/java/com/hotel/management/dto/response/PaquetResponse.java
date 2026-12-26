package com.hotel.management.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaquetResponse {

    private Long id;

    private String nom;

    private String description;

    private BigDecimal prix;

    private Boolean actif;

    private Boolean disponible;

    private BigDecimal prixTotalServices;

    private BigDecimal economie;

    private List<PaquetServiceResponse> services;
}