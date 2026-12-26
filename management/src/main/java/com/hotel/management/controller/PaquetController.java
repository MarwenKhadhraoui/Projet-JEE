package com.hotel.management.controller;

import com.hotel.management.dto.request.PaquetRequest;
import com.hotel.management.dto.response.PaquetResponse;
import com.hotel.management.service.GestionPaquetService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/paquets")
@RequiredArgsConstructor
public class PaquetController {

    private final GestionPaquetService gestionPaquetService;

    @PostMapping
    public ResponseEntity<PaquetResponse> create(
            @Valid @RequestBody PaquetRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(gestionPaquetService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<PaquetResponse>> getAll() {

        return ResponseEntity.ok(
                gestionPaquetService.getAll()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaquetResponse> getById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                gestionPaquetService.getById(id)
        );
    }

    @GetMapping("/disponibles")
    public ResponseEntity<List<PaquetResponse>>
    getPaquetsDisponibles() {

        return ResponseEntity.ok(
                gestionPaquetService.getPaquetsDisponibles()
        );
    }

    @GetMapping("/nom")
    public ResponseEntity<List<PaquetResponse>> getByNom(
            @RequestParam String nom
    ) {

        return ResponseEntity.ok(
                gestionPaquetService.getByNom(nom)
        );
    }
    @PutMapping("/{id}")
    public ResponseEntity<PaquetResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody PaquetRequest request
    ) {

        return ResponseEntity.ok(
                gestionPaquetService.update(id, request)
        );
    }

    @PatchMapping("/{id}/activer")
    public ResponseEntity<PaquetResponse> activer(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                gestionPaquetService.activer(id)
        );
    }


    @PatchMapping("/{id}/desactiver")
    public ResponseEntity<PaquetResponse> desactiver(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                gestionPaquetService.desactiver(id)
        );
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id
    ) {

        gestionPaquetService.delete(id);

        return ResponseEntity.noContent().build();
    }
}