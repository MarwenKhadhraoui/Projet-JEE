package com.hotel.management.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceHotelRequest {

    @NotBlank(message = "Le nom du service est obligatoire")
    @Size(max = 100,
            message = "Le nom ne doit pas dépasser 100 caractères")
    private String nom;

    @Size(max = 500,
            message = "La description ne doit pas dépasser 500 caractères")
    private String description;

    @NotNull(message = "Le prix est obligatoire")
    @Positive(message = "Le prix doit être positif")
    @Digits(integer = 9, fraction = 3,
            message = "Le prix doit respecter le format monétaire")
    private BigDecimal prix;
}