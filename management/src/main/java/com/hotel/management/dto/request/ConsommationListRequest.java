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
public class ConsommationListRequest {

    @NotEmpty(message = "La liste des consommations est obligatoire")
    @Valid
    private List<@NotNull ConsommationRequest> consommations;
}