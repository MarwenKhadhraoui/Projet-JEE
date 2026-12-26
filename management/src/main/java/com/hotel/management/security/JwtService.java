package com.hotel.management.security;

import com.hotel.management.entity.Utilisateur;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.util.Base64;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final JwtDecoder jwtDecoder;

    private final long expiration;
    private final String issuer;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long expiration,
            @Value("${jwt.issuer}") String issuer
    ) {

        byte[] keyBytes = Base64.getDecoder().decode(secret);

        if (keyBytes.length < 32) {
            throw new IllegalArgumentException(
                    "La clé JWT doit contenir au moins 32 octets"
            );
        }

        if (expiration <= 0) {
            throw new IllegalArgumentException(
                    "La durée de validité doit être positive"
            );
        }

        SecretKey secretKey = new SecretKeySpec(
                keyBytes,
                "HmacSHA256"
        );

        this.jwtEncoder = NimbusJwtEncoder
                .withSecretKey(secretKey)
                .algorithm(MacAlgorithm.HS256)
                .build();

        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        decoder.setJwtValidator(
                JwtValidators.createDefaultWithIssuer(issuer)
        );

        this.jwtDecoder = decoder;
        this.expiration = expiration;
        this.issuer = issuer;
    }

    public String generateToken(Utilisateur utilisateur) {

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(utilisateur.getId().toString())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expiration))
                .claim("email", utilisateur.getEmail())
                .claim("role", utilisateur.getRole().name())
                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }

    public Jwt validateToken(String token) {

        Jwt jwt = jwtDecoder.decode(token);

        if (jwt.getExpiresAt() == null
                || !jwt.getExpiresAt().isAfter(Instant.now())) {

            throw new BadJwtException(
                    "Token expiré ou expiration absente"
            );
        }

        return jwt;
    }

    public Long extractUserId(Jwt jwt) {

        try {
            return Long.valueOf(jwt.getSubject());

        } catch (NumberFormatException exception) {

            throw new BadJwtException(
                    "Identifiant utilisateur invalide"
            );
        }
    }

    public String extractEmail(Jwt jwt) {
        return jwt.getClaimAsString("email");
    }

    public String extractRole(Jwt jwt) {
        return jwt.getClaimAsString("role");
    }

    // Retourner la durée de validité en secondes
    public long getExpiration() {
        return expiration;
    }
}