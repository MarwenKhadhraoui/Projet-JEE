package com.hotel.management.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategorieResponse {

    private Long id;

    private String nom;

    private String description;

    private BigDecimal prixNuit;

    private Integer capacite;
}