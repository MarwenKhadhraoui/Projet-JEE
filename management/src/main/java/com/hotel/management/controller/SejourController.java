package com.hotel.management.controller;

import com.hotel.management.dto.response.FactureResponse;
import com.hotel.management.dto.response.SejourResponse;
import com.hotel.management.enums.StatutSejour;
import com.hotel.management.service.SejourService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sejours")
@RequiredArgsConstructor
public class SejourController {

    private final SejourService sejourService;

    @PostMapping("/{reservationId}/check-in")
    public ResponseEntity<SejourResponse> checkIn(
            @PathVariable Long reservationId
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(sejourService.checkIn(reservationId));
    }

    @PatchMapping("/{sejourId}/check-out")
    public ResponseEntity<FactureResponse> checkOut(
            @PathVariable Long sejourId
    ) {

        return ResponseEntity.ok(
                sejourService.checkOut(sejourId)
        );
    }


    @GetMapping
    public ResponseEntity<List<SejourResponse>> getAll() {

        return ResponseEntity.ok(
                sejourService.getAll()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<SejourResponse> getById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                sejourService.getById(id)
        );
    }

    @GetMapping("/reservation/{reservationId}")
    public ResponseEntity<SejourResponse> getByReservation(
            @PathVariable Long reservationId
    ) {

        return ResponseEntity.ok(
                sejourService.getByReservation(reservationId)
        );
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<SejourResponse>> getByClient(
            @PathVariable Long clientId
    ) {

        return ResponseEntity.ok(
                sejourService.getByClient(clientId)
        );
    }

    @GetMapping("/statut/{statut}")
    public ResponseEntity<List<SejourResponse>> getByStatut(
            @PathVariable StatutSejour statut
    ) {

        return ResponseEntity.ok(
                sejourService.getByStatut(statut)
        );
    }

    @GetMapping("/en-cours")
    public ResponseEntity<List<SejourResponse>>
    getSejoursEnCours() {

        return ResponseEntity.ok(
                sejourService.getSejoursEnCours()
        );
    }

    @GetMapping("/check-in-jour")
    public ResponseEntity<List<SejourResponse>>
    getCheckInDuJour() {

        return ResponseEntity.ok(
                sejourService.getCheckInDuJour()
        );
    }

    @GetMapping("/check-out-jour")
    public ResponseEntity<List<SejourResponse>>
    getCheckOutDuJour() {

        return ResponseEntity.ok(
                sejourService.getCheckOutDuJour()
        );
    }
}