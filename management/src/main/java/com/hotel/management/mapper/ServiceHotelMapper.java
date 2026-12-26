package com.hotel.management.mapper;

import com.hotel.management.dto.request.ServiceHotelRequest;
import com.hotel.management.dto.response.ServiceHotelResponse;
import com.hotel.management.entity.ServiceHotel;

import org.springframework.stereotype.Component;

@Component
public class ServiceHotelMapper {

    public ServiceHotel toEntity(ServiceHotelRequest request) {

        return ServiceHotel.builder()
                .nom(request.getNom().trim())
                .description(request.getDescription())
                .prix(request.getPrix())
                .build();
    }

    public ServiceHotelResponse toResponse(ServiceHotel service) {

        return ServiceHotelResponse.builder()
                .id(service.getId())
                .nom(service.getNom())
                .description(service.getDescription())
                .prix(service.getPrix())
                .actif(service.getActif())
                .build();
    }

    public void updateEntity(
            ServiceHotel service,
            ServiceHotelRequest request) {

        service.setNom(request.getNom().trim());
        service.setDescription(request.getDescription());
        service.setPrix(request.getPrix());
    }
}