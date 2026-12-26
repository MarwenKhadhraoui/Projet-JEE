package com.hotel.management.mapper;

import com.hotel.management.dto.request.CategorieRequest;
import com.hotel.management.dto.response.CategorieResponse;
import com.hotel.management.entity.Categorie;

import org.springframework.stereotype.Component;

@Component
public class CategorieMapper {

    public Categorie toEntity(CategorieRequest request) {

        return Categorie.builder()
                .nom(request.getNom().trim())
                .description(request.getDescription())
                .prixNuit(request.getPrixNuit())
                .capacite(request.getCapacite())
                .build();
    }

    public CategorieResponse toResponse(Categorie categorie) {

        return CategorieResponse.builder()
                .id(categorie.getId())
                .nom(categorie.getNom())
                .description(categorie.getDescription())
                .prixNuit(categorie.getPrixNuit())
                .capacite(categorie.getCapacite())
                .build();
    }

    public void updateEntity(
            Categorie categorie,
            CategorieRequest request) {

        categorie.setNom(request.getNom().trim());
        categorie.setDescription(request.getDescription());
        categorie.setPrixNuit(request.getPrixNuit());
        categorie.setCapacite(request.getCapacite());
    }
}