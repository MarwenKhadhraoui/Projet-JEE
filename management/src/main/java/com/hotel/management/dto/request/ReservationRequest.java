package com.hotel.management.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationRequest {

    @NotNull(message = "Le client est obligatoire")
    @Positive(message = "L'identifiant du client doit être positif")
    private Long clientId;

    @NotNull(message = "La chambre est obligatoire")
    @Positive(message = "L'identifiant de la chambre doit être positif")
    private Long chambreId;

    @NotNull(message = "La date d'arrivée est obligatoire")
    @FutureOrPresent(
            message = "La date d'arrivée ne peut pas être dans le passé"
    )
    private LocalDate dateArrivee;

    @NotNull(message = "La date de départ est obligatoire")
    @Future(
            message = "La date de départ doit être dans le futur"
    )
    private LocalDate dateDepart;

    @NotNull(message = "Le nombre de personnes est obligatoire")
    @Min(value = 1,
            message = "Le nombre de personnes doit être au minimum de 1")
    private Integer nombrePersonnes;
}