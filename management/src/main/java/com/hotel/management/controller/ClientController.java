package com.hotel.management.controller;

import com.hotel.management.dto.request.ClientRequest;
import com.hotel.management.dto.response.ClientResponse;
import com.hotel.management.service.ClientService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;


    @PostMapping
    public ResponseEntity<ClientResponse> create(
            @Valid @RequestBody ClientRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(clientService.create(request));
    }


    @GetMapping
    public ResponseEntity<List<ClientResponse>> getAll() {

        return ResponseEntity.ok(
                clientService.getAll()
        );
    }


    @GetMapping("/{id}")
    public ResponseEntity<ClientResponse> getById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                clientService.getById(id)
        );
    }


    @GetMapping("/cin")
    public ResponseEntity<ClientResponse> getByCin(
            @RequestParam String cin
    ) {

        return ResponseEntity.ok(
                clientService.getByCin(cin)
        );
    }


    @GetMapping("/nom")
    public ResponseEntity<List<ClientResponse>> getByNom(
            @RequestParam String nom
    ) {

        return ResponseEntity.ok(
                clientService.getByNom(nom)
        );
    }


    @GetMapping("/prenom")
    public ResponseEntity<List<ClientResponse>> getByPrenom(
            @RequestParam String prenom
    ) {

        return ResponseEntity.ok(
                clientService.getByPrenom(prenom)
        );
    }


    @GetMapping("/telephone")
    public ResponseEntity<List<ClientResponse>> getByTelephone(
            @RequestParam String telephone
    ) {

        return ResponseEntity.ok(
                clientService.getByTelephone(telephone)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClientResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ClientRequest request
    ) {

        return ResponseEntity.ok(
                clientService.update(id, request)
        );
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id
    ) {

        clientService.delete(id);

        return ResponseEntity.noContent().build();
    }


    @PatchMapping("/{clientId}/associer/{utilisateurId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ClientResponse> associerUtilisateur(
            @PathVariable Long clientId,
            @PathVariable Long utilisateurId
    ) {

        return ResponseEntity.ok(
                clientService.associerUtilisateur(
                        clientId,
                        utilisateurId
                )
        );
    }


    @PatchMapping("/{clientId}/dissocier")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ClientResponse> dissocierUtilisateur(
            @PathVariable Long clientId
    ) {

        return ResponseEntity.ok(
                clientService.dissocierUtilisateur(clientId)
        );
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<ClientResponse> getClientConnecte() {

        return ResponseEntity.ok(
                clientService.getClientConnecte()
        );
    }
}