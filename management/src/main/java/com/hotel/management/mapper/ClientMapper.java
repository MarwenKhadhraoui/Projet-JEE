package com.hotel.management.mapper;

import com.hotel.management.dto.request.ClientRequest;
import com.hotel.management.dto.response.ClientResponse;
import com.hotel.management.entity.Client;
import com.hotel.management.entity.Utilisateur;

import org.springframework.stereotype.Component;

@Component
public class ClientMapper {

    public Client toEntity(
            ClientRequest request,
            Utilisateur utilisateur) {

        return Client.builder()
                .nom(request.getNom().trim())
                .prenom(request.getPrenom().trim())
                .cin(request.getCin().trim())
                .telephone(request.getTelephone().trim())
                .adresse(request.getAdresse())
                .utilisateur(utilisateur)
                .build();
    }

    public ClientResponse toResponse(Client client) {

        Utilisateur utilisateur = client.getUtilisateur();

        return ClientResponse.builder()
                .id(client.getId())
                .nom(client.getNom())
                .prenom(client.getPrenom())
                .cin(client.getCin())
                .telephone(client.getTelephone())
                .adresse(client.getAdresse())
                .utilisateurId(
                        utilisateur != null
                                ? utilisateur.getId()
                                : null
                )
                .email(
                        utilisateur != null
                                ? utilisateur.getEmail()
                                : null
                )
                .build();
    }

    public void updateEntity(
            Client client,
            ClientRequest request,
            Utilisateur utilisateur) {

        client.setNom(request.getNom().trim());
        client.setPrenom(request.getPrenom().trim());
        client.setCin(request.getCin().trim());
        client.setTelephone(request.getTelephone().trim());
        client.setAdresse(request.getAdresse());
        client.setUtilisateur(utilisateur);
    }
}