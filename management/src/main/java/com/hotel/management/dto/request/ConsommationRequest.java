package com.hotel.management.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConsommationRequest {

    @Positive(message = "L'identifiant du service doit être positif")
    private Long serviceId;

    @Positive(message = "L'identifiant du paquet doit être positif")
    private Long paquetId;

    @NotNull(message = "La quantité est obligatoire")
    @Min(value = 1, message = "La quantité minimale est de 1")
    private Integer quantite;

    @JsonIgnore
    @AssertTrue(
            message = "Vous devez sélectionner soit un service, soit un paquet"
    )
    public boolean isPrestationValide() {

        return (serviceId != null && paquetId == null)
                || (serviceId == null && paquetId != null);
    }
}