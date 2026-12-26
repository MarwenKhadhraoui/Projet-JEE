package com.hotel.management.controller;

import com.hotel.management.dto.request.ChangePasswordRequest;
import com.hotel.management.dto.request.LoginRequest;
import com.hotel.management.dto.response.LoginResponse;
import com.hotel.management.dto.response.UtilisateurResponse;

import com.hotel.management.service.AuthService;
import com.hotel.management.service.UtilisateurService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    private final UtilisateurService utilisateurService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {

        return ResponseEntity.ok(
                authService.login(request)
        );
    }

    @GetMapping("/me")
    public ResponseEntity<UtilisateurResponse> getCurrentUser() {

        return ResponseEntity.ok(
                authService.getCurrentUser()
        );
    }


    @PatchMapping("/change-password")
    public ResponseEntity<Void> changerMotDePasse(
            @Valid @RequestBody ChangePasswordRequest request
    ) {

        utilisateurService.changerMotDePasse(request);

        return ResponseEntity.noContent().build();
    }
}