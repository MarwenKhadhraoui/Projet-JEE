package com.hotel.management.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategorieRequest {

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 100,
            message = "Le nom ne doit pas dépasser 100 caractères")
    private String nom;

    @Size(max = 500,
            message = "La description ne doit pas dépasser 500 caractères")
    private String description;

    @NotNull(message = "Le prix par nuit est obligatoire")
    @Positive(message = "Le prix par nuit doit être positif")
    @Digits(integer = 9, fraction = 3,
            message = "Le prix doit contenir au maximum 3 décimales")
    private BigDecimal prixNuit;

    @NotNull(message = "La capacité est obligatoire")
    @Min(value = 1,
            message = "La capacité minimale est de 1 personne")
    private Integer capacite;
}