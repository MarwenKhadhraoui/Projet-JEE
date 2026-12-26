package com.hotel.management.dto.request;

import jakarta.validation.constraints.*;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientRequest {

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 50)
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(max = 50)
    private String prenom;

    @NotBlank(message = "Le CIN est obligatoire")
    @Size(max = 20)
    private String cin;

    @NotBlank(message = "Le téléphone est obligatoire")
    @Size(max = 20)
    @Pattern(
            regexp = "^\\+?[0-9]{8,15}$",
            message = "Le numéro de téléphone est invalide"
    )
    private String telephone;

    @Size(max = 255)
    private String adresse;

    @Positive(message = "L'identifiant utilisateur doit être positif")
    private Long utilisateurId;
}