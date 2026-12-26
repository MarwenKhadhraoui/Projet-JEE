package com.hotel.management.config;

import com.hotel.management.entity.Utilisateur;
import com.hotel.management.enums.Role;
import com.hotel.management.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(
        name = "app.admin.enabled",
        havingValue = "true"
)
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;

    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(String... args) {

        if (utilisateurRepository.existsByRole(Role.ADMIN)) {

            log.info("Un administrateur existe déjà");
            return;
        }

        if (adminEmail.isBlank() || adminPassword.isBlank()) {

            throw new IllegalStateException(
                    "Les identifiants administrateur sont obligatoires"
            );
        }

        if (utilisateurRepository
                .existsByEmailIgnoreCase(adminEmail.trim())) {

            throw new IllegalStateException(
                    "L'email administrateur est déjà utilisé"
            );
        }

        Utilisateur admin = new Utilisateur();

        admin.setNom("Admin");
        admin.setPrenom("Hotel");
        admin.setEmail(adminEmail.trim());

        admin.setMotDePasse(
                passwordEncoder.encode(adminPassword)
        );

        admin.setRole(Role.ADMIN);
        admin.setActif(true);
        admin.setDateCreation(LocalDateTime.now());

        utilisateurRepository.save(admin);

        log.info("Administrateur initial créé avec succès");
    }
}