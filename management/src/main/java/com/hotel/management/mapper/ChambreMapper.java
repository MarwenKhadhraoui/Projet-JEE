package com.hotel.management.mapper;

import com.hotel.management.dto.request.ChambreRequest;
import com.hotel.management.dto.response.ChambreResponse;
import com.hotel.management.entity.Categorie;
import com.hotel.management.entity.Chambre;

import org.springframework.stereotype.Component;

@Component
public class ChambreMapper {

    public Chambre toEntity(
            ChambreRequest request,
            Categorie categorie) {

        return Chambre.builder()
                .numero(request.getNumero().trim())
                .etage(request.getEtage())
                .etat(request.getEtat())
                .categorie(categorie)
                .build();
    }

    public ChambreResponse toResponse(Chambre chambre) {

        Categorie categorie = chambre.getCategorie();

        return ChambreResponse.builder()
                .id(chambre.getId())
                .numero(chambre.getNumero())
                .etage(chambre.getEtage())
                .etat(chambre.getEtat())
                .categorieId(categorie.getId())
                .categorieNom(categorie.getNom())
                .prixNuit(categorie.getPrixNuit())
                .capacite(categorie.getCapacite())
                .build();
    }

    public void updateEntity(
            Chambre chambre,
            ChambreRequest request,
            Categorie categorie) {

        chambre.setNumero(request.getNumero().trim());
        chambre.setEtage(request.getEtage());
        chambre.setEtat(request.getEtat());
        chambre.setCategorie(categorie);
    }
}