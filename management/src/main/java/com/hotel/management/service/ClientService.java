package com.hotel.management.service;

import com.hotel.management.dto.request.ClientRequest;
import com.hotel.management.dto.response.ClientResponse;

import com.hotel.management.entity.Client;
import com.hotel.management.entity.Utilisateur;

import com.hotel.management.exception.BusinessException;
import com.hotel.management.exception.DuplicateResourceException;
import com.hotel.management.exception.ResourceNotFoundException;

import com.hotel.management.mapper.ClientMapper;

import com.hotel.management.repository.ClientRepository;
import com.hotel.management.repository.UtilisateurRepository;
import com.hotel.management.repository.ReservationRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONNISTE')")
public class ClientService {

    private final ClientRepository clientRepository;

    private final UtilisateurRepository utilisateurRepository;

    private final ReservationRepository reservationRepository;

    private final ClientMapper clientMapper;

    @Transactional
    public ClientResponse create(ClientRequest request) {

        String cin = request.getCin().trim();

        if (clientRepository.existsByCin(cin)) {

            throw new DuplicateResourceException(
                    "Un client possède déjà ce CIN."
            );
        }

        Utilisateur utilisateur = null;

        if (request.getUtilisateurId() != null) {

            verifierAdministrateur();

            utilisateur = trouverUtilisateurDisponible(
                    request.getUtilisateurId()
            );

            verifierIdentite(
                    request.getNom(),
                    request.getPrenom(),
                    utilisateur
            );
        }

        Client client = clientMapper.toEntity(
                request,
                utilisateur
        );

        Client savedClient = clientRepository.save(client);

        return clientMapper.toResponse(savedClient);
    }

    public List<ClientResponse> getAll() {

        return clientRepository.findAll()
                .stream()
                .map(clientMapper::toResponse)
                .toList();
    }

    public ClientResponse getById(Long id) {

        Client client = findEntityById(id);

        return clientMapper.toResponse(client);
    }


    public ClientResponse getByCin(String cin) {

        if (cin == null || cin.isBlank()) {

            throw new BusinessException(
                    "Le CIN est obligatoire."
            );
        }

        Client client = clientRepository
                .findByCin(cin.trim())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Aucun client ne possède ce CIN."
                        )
                );

        return clientMapper.toResponse(client);
    }


    public List<ClientResponse> getByNom(String nom) {

        verifierRecherche(nom);

        return clientRepository
                .findByNomContainingIgnoreCase(nom.trim())
                .stream()
                .map(clientMapper::toResponse)
                .toList();
    }

    public List<ClientResponse> getByPrenom(String prenom) {

        verifierRecherche(prenom);

        return clientRepository
                .findByPrenomContainingIgnoreCase(prenom.trim())
                .stream()
                .map(clientMapper::toResponse)
                .toList();
    }

    public List<ClientResponse> getByTelephone(
            String telephone) {

        verifierRecherche(telephone);

        return clientRepository
                .findByTelephone(telephone.trim())
                .stream()
                .map(clientMapper::toResponse)
                .toList();
    }

    @Transactional
    public ClientResponse update(
            Long id,
            ClientRequest request) {

        Client client = findEntityById(id);

        String cin = request.getCin().trim();

        if (clientRepository.existsByCinAndIdNot(cin, id)) {

            throw new DuplicateResourceException(
                    "Un autre client possède déjà ce CIN."
            );
        }

        Utilisateur utilisateur = client.getUtilisateur();

        Long utilisateurIdActuel = utilisateur != null
                ? utilisateur.getId()
                : null;

        if (request.getUtilisateurId() != null
                && !Objects.equals(
                request.getUtilisateurId(),
                utilisateurIdActuel)) {

            throw new BusinessException(
                    "Utilisez l'opération d'association de compte."
            );
        }

        if (utilisateur != null) {

            boolean identiteModifiee =
                    !utilisateur.getNom().equals(
                            request.getNom().trim())
                            || !utilisateur.getPrenom().equals(
                            request.getPrenom().trim());

            if (identiteModifiee) {

                verifierAdministrateur();

                utilisateur.setNom(request.getNom().trim());

                utilisateur.setPrenom(
                        request.getPrenom().trim()
                );

                utilisateurRepository.save(utilisateur);
            }
        }

        clientMapper.updateEntity(
                client,
                request,
                utilisateur
        );

        Client updatedClient = clientRepository.save(client);

        return clientMapper.toResponse(updatedClient);
    }

    @Transactional
    public void delete(Long id) {

        Client client = findEntityById(id);

        if (reservationRepository.existsByClient_Id(id)) {

            throw new BusinessException(
                    "Impossible de supprimer ce client "
                            + "car il possède un historique de réservations."
            );
        }

        if (client.getUtilisateur() != null) {

            throw new BusinessException(
                    "Veuillez dissocier le compte utilisateur "
                            + "avant de supprimer cette fiche client."
            );
        }

        clientRepository.delete(client);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ClientResponse associerUtilisateur(
            Long clientId,
            Long utilisateurId) {

        Client client = findEntityById(clientId);

        if (client.getUtilisateur() != null) {

            throw new BusinessException(
                    "Ce client possède déjà un compte utilisateur."
            );
        }

        Utilisateur utilisateur =
                trouverUtilisateurDisponible(utilisateurId);

        verifierIdentite(
                client.getNom(),
                client.getPrenom(),
                utilisateur
        );

        client.setUtilisateur(utilisateur);

        return clientMapper.toResponse(
                clientRepository.save(client)
        );
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ClientResponse dissocierUtilisateur(Long clientId) {

        Client client = findEntityById(clientId);

        if (client.getUtilisateur() == null) {

            throw new BusinessException(
                    "Ce client ne possède aucun compte associé."
            );
        }

        client.setUtilisateur(null);

        return clientMapper.toResponse(
                clientRepository.save(client)
        );
    }

    @PreAuthorize("hasRole('CLIENT')")
    public ClientResponse getClientConnecte() {

        String email = SecurityContextHolder
                .getContext()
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

            throw new AccessDeniedException(
                    "Ce compte est désactivé."
            );
        }

        Client client = clientRepository
                .findByUtilisateur_Id(utilisateur.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Aucune fiche client associée à ce compte."
                        )
                );

        return clientMapper.toResponse(client);
    }

    private Client findEntityById(Long id) {

        return clientRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Client introuvable avec l'id : " + id
                        )
                );
    }
    private Utilisateur trouverUtilisateurDisponible(
            Long utilisateurId) {

        Utilisateur utilisateur = utilisateurRepository
                .findById(utilisateurId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Compte utilisateur introuvable."
                        )
                );

        if (!Boolean.TRUE.equals(utilisateur.getActif())) {

            throw new BusinessException(
                    "Ce compte utilisateur est désactivé."
            );
        }

        if (clientRepository
                .existsByUtilisateur_Id(utilisateurId)) {

            throw new DuplicateResourceException(
                    "Ce compte est déjà associé à un autre client."
            );
        }

        return utilisateur;
    }
    private void verifierIdentite(
            String nom,
            String prenom,
            Utilisateur utilisateur) {

        if (!utilisateur.getNom().equalsIgnoreCase(nom.trim())
                || !utilisateur.getPrenom()
                .equalsIgnoreCase(prenom.trim())) {

            throw new BusinessException(
                    "Le nom et le prénom du client doivent "
                            + "correspondre au compte utilisateur."
            );
        }
    }
    private void verifierRecherche(String valeur) {

        if (valeur == null || valeur.isBlank()) {

            throw new BusinessException(
                    "Le critère de recherche est obligatoire."
            );
        }
    }
    private void verifierAdministrateur() {

        boolean admin = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );

        if (!admin) {

            throw new AccessDeniedException(
                    "Cette opération nécessite le rôle administrateur."
            );
        }
    }
}