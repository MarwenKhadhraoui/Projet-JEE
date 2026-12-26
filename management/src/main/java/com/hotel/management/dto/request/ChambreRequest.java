package com.hotel.management.dto.request;

import com.hotel.management.enums.EtatChambre;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChambreRequest {

    @NotBlank(message = "Le numéro de chambre est obligatoire")
    @Size(max = 10,
            message = "Le numéro ne doit pas dépasser 10 caractères")
    private String numero;

    @NotNull(message = "L'étage est obligatoire")
    @Min(value = 0,
            message = "L'étage doit être supérieur ou égal à zéro")
    private Integer etage;

    @NotNull(message = "L'état de la chambre est obligatoire")
    private EtatChambre etat;

    @NotNull(message = "La catégorie est obligatoire")
    @Positive(message = "L'identifiant de la catégorie doit être positif")
    private Long categorieId;
}