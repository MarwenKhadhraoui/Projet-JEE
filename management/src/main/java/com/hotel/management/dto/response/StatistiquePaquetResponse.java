package com.hotel.management.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatistiquePaquetResponse {

    private String paquetNom;

    private Long quantiteTotale;

    private BigDecimal montantTotal;
}