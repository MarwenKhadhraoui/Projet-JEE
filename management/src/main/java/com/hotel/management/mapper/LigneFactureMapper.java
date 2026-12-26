package com.hotel.management.mapper;

import com.hotel.management.dto.response.LigneFactureResponse;
import com.hotel.management.entity.Consommation;
import com.hotel.management.entity.LigneFacture;
import com.hotel.management.entity.Reservation;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class LigneFactureMapper {

    public LigneFacture creerLigneHebergement(
            Reservation reservation,
            int nombreNuits) {

        BigDecimal prixNuit = reservation.getPrixNuit();

        BigDecimal sousTotal = prixNuit.multiply(
                BigDecimal.valueOf(nombreNuits)
        );

        String designation = "Hébergement chambre "
                + reservation.getChambre().getNumero()
                + " - "
                + reservation.getChambre()
                .getCategorie()
                .getNom();

        return LigneFacture.builder()
                .designation(designation)
                .quantite(nombreNuits)
                .prixUnitaire(prixNuit)
                .sousTotal(sousTotal)
                .build();
    }

    public LigneFacture creerLigneConsommation(
            Consommation consommation) {

        String designation;

        if (consommation.getService() != null) {

            designation = consommation.getService().getNom();

        } else {

            designation = "Paquet - "
                    + consommation.getPaquet().getNom();
        }

        BigDecimal sousTotal = consommation.getPrixUnitaire()
                .multiply(
                        BigDecimal.valueOf(
                                consommation.getQuantite()
                        )
                );

        return LigneFacture.builder()
                .designation(designation)
                .quantite(consommation.getQuantite())
                .prixUnitaire(consommation.getPrixUnitaire())
                .sousTotal(sousTotal)
                .build();
    }

    public LigneFactureResponse toResponse(
            LigneFacture ligneFacture) {

        return LigneFactureResponse.builder()
                .id(ligneFacture.getId())
                .designation(ligneFacture.getDesignation())
                .quantite(ligneFacture.getQuantite())
                .prixUnitaire(ligneFacture.getPrixUnitaire())
                .sousTotal(ligneFacture.getSousTotal())
                .build();
    }
}