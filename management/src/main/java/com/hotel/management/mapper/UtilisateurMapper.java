package com.hotel.management.mapper;

import com.hotel.management.dto.request.UtilisateurRequest;
import com.hotel.management.dto.request.UtilisateurUpdateRequest;
import com.hotel.management.dto.response.UtilisateurResponse;
import com.hotel.management.entity.Utilisateur;

import org.springframework.stereotype.Component;

@Component
public class UtilisateurMapper {
    public Utilisateur toEntity(
            UtilisateurRequest request,
            String motDePasseEncode) {

        return Utilisateur.builder()
                .nom(request.getNom().trim())
                .prenom(request.getPrenom().trim())
                .email(request.getEmail().trim())
                .motDePasse(motDePasseEncode)
                .role(request.getRole())
                .build();
    }
    public UtilisateurResponse toResponse(
            Utilisateur utilisateur) {

        return UtilisateurResponse.builder()
                .id(utilisateur.getId())
                .nom(utilisateur.getNom())
                .prenom(utilisateur.getPrenom())
                .email(utilisateur.getEmail())
                .role(utilisateur.getRole())
                .actif(utilisateur.getActif())
                .dateCreation(utilisateur.getDateCreation())
                .build();
    }

    public void updateEntity(
            Utilisateur utilisateur,
            UtilisateurUpdateRequest request) {

        utilisateur.setNom(request.getNom().trim());
        utilisateur.setPrenom(request.getPrenom().trim());
        utilisateur.setEmail(request.getEmail().trim());
        utilisateur.setRole(request.getRole());
    }
}