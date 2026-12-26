package com.hotel.management.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientResponse {

    private Long id;

    private String nom;

    private String prenom;

    private String cin;

    private String telephone;

    private String adresse;

    private Long utilisateurId;

    private String email;
}