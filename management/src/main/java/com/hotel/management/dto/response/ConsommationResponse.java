package com.hotel.management.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConsommationResponse {

    private Long id;

    private Long sejourId;

    private LocalDateTime dateConsommation;

    private Integer quantite;

    private BigDecimal prixUnitaire;

    private BigDecimal sousTotal;

    private Long serviceId;

    private String serviceNom;

    private Long paquetId;

    private String paquetNom;

    private String typePrestation;
}