package com.hotel.management.controller;

import com.hotel.management.dto.request.ServiceHotelRequest;
import com.hotel.management.dto.response.ServiceHotelResponse;
import com.hotel.management.service.ServiceHotelService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
public class ServiceHotelController {

    private final ServiceHotelService serviceHotelService;
    
    @PostMapping
    public ResponseEntity<ServiceHotelResponse> create(
            @Valid @RequestBody ServiceHotelRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(serviceHotelService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<ServiceHotelResponse>> getAll() {

        return ResponseEntity.ok(
                serviceHotelService.getAll()
        );
    }


    @GetMapping("/{id}")
    public ResponseEntity<ServiceHotelResponse> getById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                serviceHotelService.getById(id)
        );
    }

    @GetMapping("/disponibles")
    public ResponseEntity<List<ServiceHotelResponse>>
    getServicesDisponibles() {

        return ResponseEntity.ok(
                serviceHotelService.getServicesDisponibles()
        );
    }

    @GetMapping("/inactifs")
    public ResponseEntity<List<ServiceHotelResponse>>
    getServicesInactifs() {

        return ResponseEntity.ok(
                serviceHotelService.getServicesInactifs()
        );
    }

    @GetMapping("/nom")
    public ResponseEntity<List<ServiceHotelResponse>> getByNom(
            @RequestParam String nom
    ) {

        return ResponseEntity.ok(
                serviceHotelService.getByNom(nom)
        );
    }

    @GetMapping("/prix")
    public ResponseEntity<List<ServiceHotelResponse>> getByPrix(
            @RequestParam BigDecimal prixMin,
            @RequestParam BigDecimal prixMax
    ) {

        return ResponseEntity.ok(
                serviceHotelService.getByPrix(
                        prixMin,
                        prixMax
                )
        );
    }
    @PutMapping("/{id}")
    public ResponseEntity<ServiceHotelResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ServiceHotelRequest request
    ) {

        return ResponseEntity.ok(
                serviceHotelService.update(id, request)
        );
    }

    @PatchMapping("/{id}/activer")
    public ResponseEntity<ServiceHotelResponse> activer(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                serviceHotelService.activer(id)
        );
    }

    @PatchMapping("/{id}/desactiver")
    public ResponseEntity<ServiceHotelResponse> desactiver(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                serviceHotelService.desactiver(id)
        );
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id
    ) {

        serviceHotelService.delete(id);

        return ResponseEntity.noContent().build();
    }
}