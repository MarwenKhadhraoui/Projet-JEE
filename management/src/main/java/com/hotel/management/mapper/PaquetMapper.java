package com.hotel.management.mapper;

import com.hotel.management.dto.request.PaquetRequest;
import com.hotel.management.dto.response.PaquetResponse;
import com.hotel.management.dto.response.PaquetServiceResponse;
import com.hotel.management.entity.Paquet;
import com.hotel.management.entity.PaquetService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PaquetMapper {

    private final PaquetServiceMapper paquetServiceMapper;

    public Paquet toEntity(PaquetRequest request) {

        return Paquet.builder()
                .nom(request.getNom().trim())
                .description(request.getDescription())
                .prix(request.getPrix())
                .build();
    }

    public PaquetResponse toResponse(
            Paquet paquet,
            List<PaquetService> composition) {

        List<PaquetServiceResponse> services =
                composition.stream()
                        .map(paquetServiceMapper::toResponse)
                        .toList();

        BigDecimal prixTotalServices = services.stream()
                .map(PaquetServiceResponse::getSousTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal economie =
                prixTotalServices.subtract(paquet.getPrix());

        boolean disponible =
                Boolean.TRUE.equals(paquet.getActif())
                        && !services.isEmpty()
                        && services.stream()
                        .allMatch(service ->
                                Boolean.TRUE.equals(
                                        service.getActif()
                                )
                        );

        return PaquetResponse.builder()
                .id(paquet.getId())
                .nom(paquet.getNom())
                .description(paquet.getDescription())
                .prix(paquet.getPrix())
                .actif(paquet.getActif())
                .disponible(disponible)
                .prixTotalServices(prixTotalServices)
                .economie(economie)
                .services(services)
                .build();
    }

    public void updateEntity(
            Paquet paquet,
            PaquetRequest request) {

        paquet.setNom(request.getNom().trim());
        paquet.setDescription(request.getDescription());
        paquet.setPrix(request.getPrix());
    }
}