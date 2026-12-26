package com.hotel.management.service;

import com.hotel.management.dto.request.LoginRequest;
import com.hotel.management.dto.response.LoginResponse;
import com.hotel.management.dto.response.UtilisateurResponse;
import com.hotel.management.entity.Utilisateur;
import com.hotel.management.mapper.UtilisateurMapper;
import com.hotel.management.repository.UtilisateurRepository;
import com.hotel.management.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final AuthenticationManager authenticationManager;

    private final UtilisateurRepository utilisateurRepository;

    private final UtilisateurMapper utilisateurMapper;

    private final JwtService jwtService;


    public LoginResponse login(LoginRequest request) {

        if (request == null
                || request.getEmail() == null
                || request.getEmail().isBlank()
                || request.getMotDePasse() == null
                || request.getMotDePasse().isBlank()) {

            throw new BadCredentialsException(
                    "Email ou mot de passe incorrect"
            );
        }

        Authentication authentication =
                authenticationManager.authenticate(
                        UsernamePasswordAuthenticationToken
                                .unauthenticated(
                                        request.getEmail().trim(),
                                        request.getMotDePasse()
                                )
                );

        Utilisateur utilisateur = findActiveUserByEmail(
                authentication.getName()
        );

        String token = jwtService.generateToken(utilisateur);

        return LoginResponse.builder()
                .token(token)
                .type("Bearer")
                .expiresIn(jwtService.getExpiration())
                .utilisateur(
                        utilisateurMapper.toResponse(utilisateur)
                )
                .build();
    }


    @PreAuthorize("isAuthenticated()")
    public UtilisateurResponse getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            throw new BadCredentialsException(
                    "Utilisateur non authentifié"
            );
        }

        Utilisateur utilisateur = findActiveUserByEmail(
                authentication.getName()
        );

        return utilisateurMapper.toResponse(utilisateur);
    }


    private Utilisateur findActiveUserByEmail(String email) {

        return utilisateurRepository
                .findByEmailIgnoreCase(email)
                .filter(utilisateur ->
                        Boolean.TRUE.equals(utilisateur.getActif())
                )
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Authentification impossible"
                        )
                );
    }
}