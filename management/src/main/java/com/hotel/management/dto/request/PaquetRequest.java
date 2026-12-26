package com.hotel.management.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaquetRequest {

    @NotBlank(message = "Le nom du paquet est obligatoire")
    @Size(max = 100,
            message = "Le nom ne doit pas dépasser 100 caractères")
    private String nom;

    @Size(max = 500,
            message = "La description ne doit pas dépasser 500 caractères")
    private String description;

    @NotNull(message = "Le prix du paquet est obligatoire")
    @Positive(message = "Le prix doit être positif")
    @Digits(integer = 9, fraction = 3,
            message = "Le prix doit respecter le format monétaire")
    private BigDecimal prix;

    @NotEmpty(message = "Le paquet doit contenir au moins un service")
    @Valid
    private List<@NotNull PaquetServiceRequest> services;
}