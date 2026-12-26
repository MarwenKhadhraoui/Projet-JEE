package com.hotel.management.controller;

import com.hotel.management.dto.request.ChambreRequest;
import com.hotel.management.dto.response.ChambreResponse;
import com.hotel.management.service.ChambreService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/chambres")
@RequiredArgsConstructor
public class ChambreController {

    private final ChambreService chambreService;


    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ChambreResponse> create(
            @Valid @RequestBody ChambreRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(chambreService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<ChambreResponse>> getAll() {

        return ResponseEntity.ok(
                chambreService.getAll()
        );
    }


    @GetMapping("/{id}")
    public ResponseEntity<ChambreResponse> getById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                chambreService.getById(id)
        );
    }


    @GetMapping("/numero/{numero}")
    public ResponseEntity<ChambreResponse> getByNumero(
            @PathVariable String numero
    ) {

        return ResponseEntity.ok(
                chambreService.getByNumero(numero)
        );
    }


    @GetMapping("/categorie/{categorieId}")
    public ResponseEntity<List<ChambreResponse>> getByCategorie(
            @PathVariable Long categorieId
    ) {

        return ResponseEntity.ok(
                chambreService.getByCategorie(categorieId)
        );
    }


    @GetMapping("/disponibles")
    public ResponseEntity<List<ChambreResponse>>
    getChambresDisponibles(

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateArrivee,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateDepart,

            @RequestParam
            Integer nombrePersonnes
    ) {

        return ResponseEntity.ok(
                chambreService.getChambresDisponibles(
                        dateArrivee,
                        dateDepart,
                        nombrePersonnes
                )
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ChambreResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ChambreRequest request
    ) {

        return ResponseEntity.ok(
                chambreService.update(id, request)
        );
    }
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(
            @PathVariable Long id
    ) {

        chambreService.delete(id);

        return ResponseEntity.noContent().build();
    }
}