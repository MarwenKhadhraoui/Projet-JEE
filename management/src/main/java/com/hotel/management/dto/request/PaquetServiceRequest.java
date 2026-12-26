package com.hotel.management.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaquetServiceRequest {

    @NotNull(message = "Le service est obligatoire")
    @Positive(message = "L'identifiant du service doit être positif")
    private Long serviceId;

    @NotNull(message = "La quantité est obligatoire")
    @Min(value = 1,
            message = "La quantité doit être au minimum de 1")
    private Integer quantite;
}