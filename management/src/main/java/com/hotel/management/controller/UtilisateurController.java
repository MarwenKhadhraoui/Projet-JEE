package com.hotel.management.controller;

import com.hotel.management.dto.request.UtilisateurRequest;
import com.hotel.management.dto.request.UtilisateurUpdateRequest;
import com.hotel.management.dto.response.UtilisateurResponse;
import com.hotel.management.enums.Role;
import com.hotel.management.service.UtilisateurService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/utilisateurs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    @PostMapping
    public ResponseEntity<UtilisateurResponse> create(
            @Valid @RequestBody UtilisateurRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(utilisateurService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<UtilisateurResponse>> getAll() {

        return ResponseEntity.ok(
                utilisateurService.getAll()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<UtilisateurResponse> getById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                utilisateurService.getById(id)
        );
    }

    @GetMapping("/email")
    public ResponseEntity<UtilisateurResponse> getByEmail(
            @RequestParam String email
    ) {

        return ResponseEntity.ok(
                utilisateurService.getByEmail(email)
        );
    }

    @GetMapping("/role/{role}")
    public ResponseEntity<List<UtilisateurResponse>> getByRole(
            @PathVariable Role role
    ) {

        return ResponseEntity.ok(
                utilisateurService.getByRole(role)
        );
    }

    @GetMapping("/actifs")
    public ResponseEntity<List<UtilisateurResponse>>
    getUtilisateursActifs() {

        return ResponseEntity.ok(
                utilisateurService.getUtilisateursActifs()
        );
    }


    @PutMapping("/{id}")
    public ResponseEntity<UtilisateurResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UtilisateurUpdateRequest request
    ) {

        return ResponseEntity.ok(
                utilisateurService.update(id, request)
        );
    }

    @PatchMapping("/{id}/activer")
    public ResponseEntity<UtilisateurResponse> activer(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                utilisateurService.activer(id)
        );
    }
    @PatchMapping("/{id}/desactiver")
    public ResponseEntity<UtilisateurResponse> desactiver(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                utilisateurService.desactiver(id)
        );
    }
}