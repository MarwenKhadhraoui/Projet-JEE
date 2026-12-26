package com.hotel.management.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RevenuMensuelResponse {

    private Integer mois;

    private BigDecimal montant;
}