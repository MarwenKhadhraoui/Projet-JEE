package com.hotel.management.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatistiqueServiceResponse {

    private String serviceNom;

    private Long quantiteTotale;

    private BigDecimal montantTotal;
}