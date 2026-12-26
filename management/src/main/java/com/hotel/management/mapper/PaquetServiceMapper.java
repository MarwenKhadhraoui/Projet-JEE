package com.hotel.management.mapper;

import com.hotel.management.dto.request.PaquetServiceRequest;
import com.hotel.management.dto.response.PaquetServiceResponse;
import com.hotel.management.entity.Paquet;
import com.hotel.management.entity.PaquetService;
import com.hotel.management.entity.ServiceHotel;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class PaquetServiceMapper {

    public PaquetService toEntity(
            PaquetServiceRequest request,
            Paquet paquet,
            ServiceHotel service) {

        return PaquetService.builder()
                .paquet(paquet)
                .service(service)
                .quantite(request.getQuantite())
                .build();
    }

    public PaquetServiceResponse toResponse(
            PaquetService paquetService) {

        ServiceHotel service = paquetService.getService();

        BigDecimal sousTotal = service.getPrix()
                .multiply(
                        BigDecimal.valueOf(
                                paquetService.getQuantite()
                        )
                );

        return PaquetServiceResponse.builder()
                .id(paquetService.getId())
                .serviceId(service.getId())
                .serviceNom(service.getNom())
                .prixUnitaire(service.getPrix())
                .quantite(paquetService.getQuantite())
                .sousTotal(sousTotal)
                .actif(service.getActif())
                .build();
    }

    public void updateEntity(
            PaquetService paquetService,
            PaquetServiceRequest request) {

        paquetService.setQuantite(request.getQuantite());
    }
}