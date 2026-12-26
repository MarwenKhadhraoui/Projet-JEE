package com.hotel.management.controller;

import com.hotel.management.dto.request.ReservationRequest;
import com.hotel.management.dto.response.ReservationResponse;
import com.hotel.management.enums.StatutReservation;
import com.hotel.management.service.ReservationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;


    @PostMapping
    public ResponseEntity<ReservationResponse> create(
            @Valid @RequestBody ReservationRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(reservationService.create(request));
    }


    @GetMapping
    public ResponseEntity<List<ReservationResponse>> getAll() {

        return ResponseEntity.ok(
                reservationService.getAll()
        );
    }


    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                reservationService.getById(id)
        );
    }


    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<ReservationResponse>> getByClient(
            @PathVariable Long clientId
    ) {

        return ResponseEntity.ok(
                reservationService.getByClient(clientId)
        );
    }


    @GetMapping("/chambre/{chambreId}")
    public ResponseEntity<List<ReservationResponse>> getByChambre(
            @PathVariable Long chambreId
    ) {

        return ResponseEntity.ok(
                reservationService.getByChambre(chambreId)
        );
    }


    @GetMapping("/statut/{statut}")
    public ResponseEntity<List<ReservationResponse>> getByStatut(
            @PathVariable StatutReservation statut
    ) {

        return ResponseEntity.ok(
                reservationService.getByStatut(statut)
        );
    }

    @GetMapping("/receptionniste/{receptionnisteId}")
    public ResponseEntity<List<ReservationResponse>>
    getByReceptionniste(
            @PathVariable Long receptionnisteId
    ) {

        return ResponseEntity.ok(
                reservationService.getByReceptionniste(
                        receptionnisteId
                )
        );
    }


    @PutMapping("/{id}")
    public ResponseEntity<ReservationResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ReservationRequest request
    ) {

        return ResponseEntity.ok(
                reservationService.update(id, request)
        );
    }


    @PatchMapping("/{id}/confirmer")
    public ResponseEntity<ReservationResponse> confirmer(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                reservationService.confirmer(id)
        );
    }


    @PatchMapping("/{id}/refuser")
    public ResponseEntity<ReservationResponse> refuser(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                reservationService.refuser(id)
        );
    }

    @PatchMapping("/{id}/annuler")
    public ResponseEntity<ReservationResponse> annuler(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                reservationService.annuler(id)
        );
    }


    @GetMapping("/arrivees-jour")
    public ResponseEntity<List<ReservationResponse>>
    getArriveesDuJour() {

        return ResponseEntity.ok(
                reservationService.getArriveesDuJour()
        );
    }


    @GetMapping("/departs-jour")
    public ResponseEntity<List<ReservationResponse>>
    getDepartsDuJour() {

        return ResponseEntity.ok(
                reservationService.getDepartsDuJour()
        );
    }
}