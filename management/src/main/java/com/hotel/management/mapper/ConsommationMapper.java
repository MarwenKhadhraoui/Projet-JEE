package com.hotel.management.mapper;

import com.hotel.management.dto.request.ConsommationRequest;
import com.hotel.management.dto.response.ConsommationResponse;

import com.hotel.management.entity.Consommation;
import com.hotel.management.entity.Paquet;
import com.hotel.management.entity.Sejour;
import com.hotel.management.entity.ServiceHotel;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ConsommationMapper {

    public Consommation toEntityService(
            ConsommationRequest request,
            Sejour sejour,
            ServiceHotel service) {

        return Consommation.builder()
                .sejour(sejour)
                .service(service)
                .paquet(null)
                .quantite(request.getQuantite())
                .prixUnitaire(service.getPrix())
                .build();
    }

    public Consommation toEntityPaquet(
            ConsommationRequest request,
            Sejour sejour,
            Paquet paquet) {

        return Consommation.builder()
                .sejour(sejour)
                .service(null)
                .paquet(paquet)
                .quantite(request.getQuantite())
                .prixUnitaire(paquet.getPrix())
                .build();
    }
    public ConsommationResponse toResponse(
            Consommation consommation) {

        ServiceHotel service = consommation.getService();

        Paquet paquet = consommation.getPaquet();

        BigDecimal sousTotal = consommation.getPrixUnitaire()
                .multiply(
                        BigDecimal.valueOf(
                                consommation.getQuantite()
                        )
                );

        return ConsommationResponse.builder()
                .id(consommation.getId())
                .sejourId(consommation.getSejour().getId())
                .dateConsommation(
                        consommation.getDateConsommation()
                )
                .quantite(consommation.getQuantite())
                .prixUnitaire(consommation.getPrixUnitaire())
                .sousTotal(sousTotal)

                .serviceId(
                        service != null ? service.getId() : null
                )

                .serviceNom(
                        service != null ? service.getNom() : null
                )

                .paquetId(
                        paquet != null ? paquet.getId() : null
                )

                .paquetNom(
                        paquet != null ? paquet.getNom() : null
                )

                .typePrestation(
                        service != null ? "SERVICE" : "PAQUET"
                )

                .build();
    }
    public void updateQuantite(
            Consommation consommation,
            Integer quantite) {

        consommation.setQuantite(quantite);
    }
}