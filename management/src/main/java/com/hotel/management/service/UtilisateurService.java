package com.hotel.management.service;

import com.hotel.management.dto.request.ChangePasswordRequest;
import com.hotel.management.dto.request.UtilisateurRequest;
import com.hotel.management.dto.request.UtilisateurUpdateRequest;
import com.hotel.management.dto.response.UtilisateurResponse;

import com.hotel.management.entity.Utilisateur;
import com.hotel.management.enums.Role;

import com.hotel.management.exception.BusinessException;
import com.hotel.management.exception.DuplicateResourceException;
import com.hotel.management.exception.ResourceNotFoundException;

import com.hotel.management.mapper.UtilisateurMapper;

import com.hotel.management.repository.ClientRepository;
import com.hotel.management.repository.UtilisateurRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMIN')")
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;

    private final ClientRepository clientRepository;

    private final UtilisateurMapper utilisateurMapper;

    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UtilisateurResponse create(
            UtilisateurRequest request) {

        String email = normaliserEmail(request.getEmail());

        if (utilisateurRepository.existsByEmailIgnoreCase(email)) {

            throw new DuplicateResourceException(
                    "Cette adresse email est déjà utilisée."
            );
        }

        verifierLongueurMotDePasse(
                request.getMotDePasse()
        );

        String motDePasseEncode = passwordEncoder.encode(
                request.getMotDePasse()
        );

        Utilisateur utilisateur = utilisateurMapper.toEntity(
                request,
                motDePasseEncode
        );

        utilisateur.setEmail(email);

        Utilisateur savedUtilisateur =
                utilisateurRepository.save(utilisateur);

        return utilisateurMapper.toResponse(savedUtilisateur);
    }
    public List<UtilisateurResponse> getAll() {

        return utilisateurRepository.findAll()
                .stream()
                .map(utilisateurMapper::toResponse)
                .toList();
    }


    public UtilisateurResponse getById(Long id) {

        Utilisateur utilisateur = findEntityById(id);

        return utilisateurMapper.toResponse(utilisateur);
    }

    public UtilisateurResponse getByEmail(String email) {

        Utilisateur utilisateur = utilisateurRepository
                .findByEmailIgnoreCase(normaliserEmail(email))
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Utilisateur introuvable."
                        )
                );

        return utilisateurMapper.toResponse(utilisateur);
    }

    public List<UtilisateurResponse> getByRole(Role role) {

        return utilisateurRepository.findByRole(role)
                .stream()
                .map(utilisateurMapper::toResponse)
                .toList();
    }


    public List<UtilisateurResponse> getUtilisateursActifs() {

        return utilisateurRepository.findByActifTrue()
                .stream()
                .map(utilisateurMapper::toResponse)
                .toList();
    }


    @Transactional
    public UtilisateurResponse update(
            Long id,
            UtilisateurUpdateRequest request) {

        Utilisateur utilisateur = findEntityById(id);

        String email = normaliserEmail(request.getEmail());

        if (utilisateurRepository
                .existsByEmailIgnoreCaseAndIdNot(email, id)) {

            throw new DuplicateResourceException(
                    "Cette adresse email est déjà utilisée."
            );
        }

        if (utilisateur.getRole() == Role.ADMIN
                && request.getRole() != Role.ADMIN
                && estUtilisateurConnecte(utilisateur)) {

            throw new BusinessException(
                    "Vous ne pouvez pas retirer votre propre rôle administrateur."
            );
        }

        if (clientRepository.existsByUtilisateur_Id(id)
                && (!utilisateur.getNom().equals(request.getNom().trim())
                || !utilisateur.getPrenom().equals(request.getPrenom().trim()))) {

            throw new BusinessException(
                    "Ce compte possède une fiche client. "
                            + "Les informations d'identité doivent être "
                            + "modifiées de manière synchronisée."
            );
        }

        utilisateurMapper.updateEntity(utilisateur, request);

        utilisateur.setEmail(email);

        Utilisateur updatedUtilisateur =
                utilisateurRepository.save(utilisateur);

        return utilisateurMapper.toResponse(updatedUtilisateur);
    }

    @Transactional
    public UtilisateurResponse activer(Long id) {

        Utilisateur utilisateur = findEntityById(id);

        if (Boolean.TRUE.equals(utilisateur.getActif())) {

            throw new BusinessException(
                    "Ce compte est déjà actif."
            );
        }

        utilisateur.setActif(true);

        return utilisateurMapper.toResponse(
                utilisateurRepository.save(utilisateur)
        );
    }
    @Transactional
    public UtilisateurResponse desactiver(Long id) {

        Utilisateur utilisateur = findEntityById(id);

        if (estUtilisateurConnecte(utilisateur)) {

            throw new BusinessException(
                    "Vous ne pouvez pas désactiver votre propre compte."
            );
        }

        if (Boolean.FALSE.equals(utilisateur.getActif())) {

            throw new BusinessException(
                    "Ce compte est déjà désactivé."
            );
        }

        utilisateur.setActif(false);

        return utilisateurMapper.toResponse(
                utilisateurRepository.save(utilisateur)
        );
    }

    @Transactional
    @PreAuthorize("isAuthenticated()")
    public void changerMotDePasse(
            ChangePasswordRequest request) {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        Utilisateur utilisateur = utilisateurRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Utilisateur connecté introuvable."
                        )
                );

        if (!Boolean.TRUE.equals(utilisateur.getActif())) {

            throw new BusinessException(
                    "Ce compte est désactivé."
            );
        }

        if (!passwordEncoder.matches(
                request.getAncienMotDePasse(),
                utilisateur.getMotDePasse())) {

            throw new BusinessException(
                    "L'ancien mot de passe est incorrect."
            );
        }

        if (!request.getNouveauMotDePasse().equals(
                request.getConfirmationMotDePasse())) {

            throw new BusinessException(
                    "Les mots de passe ne correspondent pas."
            );
        }

        verifierLongueurMotDePasse(
                request.getNouveauMotDePasse()
        );

        if (passwordEncoder.matches(
                request.getNouveauMotDePasse(),
                utilisateur.getMotDePasse())) {

            throw new BusinessException(
                    "Le nouveau mot de passe doit être "
                            + "différent de l'ancien."
            );
        }

        String nouveauMotDePasseEncode =
                passwordEncoder.encode(
                        request.getNouveauMotDePasse()
                );

        utilisateur.setMotDePasse(nouveauMotDePasseEncode);

        utilisateurRepository.save(utilisateur);
    }

    private Utilisateur findEntityById(Long id) {

        return utilisateurRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Utilisateur introuvable avec l'id : " + id
                        )
                );
    }
    private String normaliserEmail(String email) {

        if (email == null || email.isBlank()) {

            throw new BusinessException(
                    "L'adresse email est obligatoire."
            );
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }
    private boolean estUtilisateurConnecte(
            Utilisateur utilisateur) {

        String emailConnecte = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return utilisateur.getEmail()
                .equalsIgnoreCase(emailConnecte);
    }
    private void verifierLongueurMotDePasse(
            String motDePasse) {

        if (motDePasse == null
                || motDePasse.isBlank()
                || motDePasse.length() < 8) {

            throw new BusinessException(
                    "Le mot de passe doit contenir "
                            + "au minimum 8 caractères."
            );
        }
        if (motDePasse.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new BusinessException(
                    "Le mot de passe dépasse la limite de 72 octets."
            );
        }
    }
}