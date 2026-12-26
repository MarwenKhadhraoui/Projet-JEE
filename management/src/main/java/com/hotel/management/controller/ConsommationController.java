package com.hotel.management.controller;

import com.hotel.management.dto.request.ConsommationListRequest;
import com.hotel.management.dto.response.ConsommationResponse;
import com.hotel.management.service.ConsommationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ConsommationController {

    private final ConsommationService consommationService;

    @PostMapping("/sejours/{sejourId}/consommations")
    public ResponseEntity<List<ConsommationResponse>> create(
            @PathVariable Long sejourId,
            @Valid @RequestBody ConsommationListRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        consommationService.create(
                                sejourId,
                                request
                        )
                );
    }

    @GetMapping("/consommations")
    public ResponseEntity<List<ConsommationResponse>> getAll() {

        return ResponseEntity.ok(
                consommationService.getAll()
        );
    }

    @GetMapping("/consommations/{id}")
    public ResponseEntity<ConsommationResponse> getById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                consommationService.getById(id)
        );
    }

    @GetMapping("/sejours/{sejourId}/consommations")
    public ResponseEntity<List<ConsommationResponse>> getBySejour(
            @PathVariable Long sejourId
    ) {

        return ResponseEntity.ok(
                consommationService.getBySejour(sejourId)
        );
    }

    @GetMapping("/consommations/client/{clientId}")
    public ResponseEntity<List<ConsommationResponse>> getByClient(
            @PathVariable Long clientId
    ) {

        return ResponseEntity.ok(
                consommationService.getByClient(clientId)
        );
    }

    @GetMapping("/consommations/service/{serviceId}")
    public ResponseEntity<List<ConsommationResponse>> getByService(
            @PathVariable Long serviceId
    ) {

        return ResponseEntity.ok(
                consommationService.getByService(serviceId)
        );
    }

    @GetMapping("/consommations/paquet/{paquetId}")
    public ResponseEntity<List<ConsommationResponse>> getByPaquet(
            @PathVariable Long paquetId
    ) {

        return ResponseEntity.ok(
                consommationService.getByPaquet(paquetId)
        );
    }

    @PatchMapping("/consommations/{id}/quantite")
    public ResponseEntity<ConsommationResponse> update(
            @PathVariable Long id,
            @RequestParam Integer quantite
    ) {

        return ResponseEntity.ok(
                consommationService.update(id, quantite)
        );
    }

    @DeleteMapping("/consommations/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id
    ) {

        consommationService.delete(id);

        return ResponseEntity.noContent().build();
    }


    @GetMapping("/sejours/{sejourId}/consommations/total")
    public ResponseEntity<BigDecimal> calculerTotal(
            @PathVariable Long sejourId
    ) {

        return ResponseEntity.ok(
                consommationService.calculerTotal(sejourId)
        );
    }


    @GetMapping("/consommations/periode")
    public ResponseEntity<List<ConsommationResponse>> getByPeriode(

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime debut,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime fin
    ) {

        return ResponseEntity.ok(
                consommationService.getByPeriode(debut, fin)
        );
    }
}