package com.hotel.management.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ListeConsommationsRequest {

    @NotEmpty(
            message = "Vous devez ajouter au moins une consommation"
    )
    @Valid
    private List<@NotNull ConsommationRequest> consommations;
}