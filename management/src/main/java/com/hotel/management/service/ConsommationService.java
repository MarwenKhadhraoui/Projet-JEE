package com.hotel.management.service;

import com.hotel.management.dto.request.ConsommationListRequest;
import com.hotel.management.dto.request.ConsommationRequest;
import com.hotel.management.dto.response.ConsommationResponse;

import com.hotel.management.entity.Client;
import com.hotel.management.entity.Consommation;
import com.hotel.management.entity.Paquet;
import com.hotel.management.entity.PaquetService;
import com.hotel.management.entity.Sejour;
import com.hotel.management.entity.ServiceHotel;
import com.hotel.management.entity.Utilisateur;

import com.hotel.management.enums.StatutSejour;

import com.hotel.management.exception.BusinessException;
import com.hotel.management.exception.ResourceNotFoundException;

import com.hotel.management.mapper.ConsommationMapper;

import com.hotel.management.repository.ClientRepository;
import com.hotel.management.repository.ConsommationRepository;
import com.hotel.management.repository.PaquetRepository;
import com.hotel.management.repository.PaquetServiceRepository;
import com.hotel.management.repository.SejourRepository;
import com.hotel.management.repository.ServiceHotelRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@PreAuthorize(
        "hasAnyRole('ADMIN', 'RECEPTIONNISTE', 'COMPTABLE')"
)
public class ConsommationService {

    private final ConsommationRepository consommationRepository;

    private final SejourRepository sejourRepository;

    private final ServiceHotelRepository serviceHotelRepository;

    private final PaquetRepository paquetRepository;

    private final PaquetServiceRepository paquetServiceRepository;

    private final ClientRepository clientRepository;

    private final ConsommationMapper consommationMapper;
    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasAnyRole('RECEPTIONNISTE', 'CLIENT')")
    public List<ConsommationResponse> create(
            Long sejourId,
            ConsommationListRequest request) {

        Sejour sejour = findSejourForUpdate(sejourId);

        verifierAccesSejour(sejour);

        verifierSejourActif(sejour);

        if (request == null
                || request.getConsommations() == null
                || request.getConsommations().isEmpty()) {

            throw new BusinessException(
                    "La liste des consommations est obligatoire."
            );
        }

        List<Consommation> consommations = new ArrayList<>();

        for (ConsommationRequest demande
                : request.getConsommations()) {

            verifierDemande(demande);

            Consommation consommation;

            if (demande.getServiceId() != null) {

                ServiceHotel service = findServiceDisponible(
                        demande.getServiceId()
                );

                consommation = consommationMapper.toEntityService(
                        demande,
                        sejour,
                        service
                );

            } else {

                Paquet paquet = findPaquetDisponible(
                        demande.getPaquetId()
                );

                consommation = consommationMapper.toEntityPaquet(
                        demande,
                        sejour,
                        paquet
                );
            }

            consommations.add(consommation);
        }

        List<Consommation> savedConsommations =
                consommationRepository.saveAll(consommations);

        return savedConsommations.stream()
                .map(consommationMapper::toResponse)
                .toList();
    }

    public List<ConsommationResponse> getAll() {

        return consommationRepository.findAll()
                .stream()
                .map(consommationMapper::toResponse)
                .toList();
    }

    @PreAuthorize(
            "hasAnyRole('ADMIN', 'RECEPTIONNISTE', 'COMPTABLE', 'CLIENT')"
    )
    public ConsommationResponse getById(Long id) {

        Consommation consommation = findEntityById(id);

        verifierAccesSejour(consommation.getSejour());

        return consommationMapper.toResponse(consommation);
    }

    @PreAuthorize(
            "hasAnyRole('ADMIN', 'RECEPTIONNISTE', 'COMPTABLE', 'CLIENT')"
    )
    public List<ConsommationResponse> getBySejour(
            Long sejourId) {

        Sejour sejour = findSejourById(sejourId);

        verifierAccesSejour(sejour);

        return consommationRepository
                .trouverDetailsConsommations(sejourId)
                .stream()
                .map(consommationMapper::toResponse)
                .toList();
    }

    public List<ConsommationResponse> getByClient(
            Long clientId) {

        if (!clientRepository.existsById(clientId)) {

            throw new ResourceNotFoundException(
                    "Client introuvable avec l'id : " + clientId
            );
        }

        return consommationRepository
                .findBySejour_Reservation_Client_Id(clientId)
                .stream()
                .map(consommationMapper::toResponse)
                .toList();
    }

    public List<ConsommationResponse> getByService(
            Long serviceId) {

        if (!serviceHotelRepository.existsById(serviceId)) {

            throw new ResourceNotFoundException(
                    "Service introuvable avec l'id : " + serviceId
            );
        }

        return consommationRepository.findByService_Id(serviceId)
                .stream()
                .map(consommationMapper::toResponse)
                .toList();
    }

    public List<ConsommationResponse> getByPaquet(
            Long paquetId) {

        if (!paquetRepository.existsById(paquetId)) {

            throw new ResourceNotFoundException(
                    "Paquet introuvable avec l'id : " + paquetId
            );
        }

        return consommationRepository.findByPaquet_Id(paquetId)
                .stream()
                .map(consommationMapper::toResponse)
                .toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasRole('RECEPTIONNISTE')")
    public ConsommationResponse update(
            Long id,
            Integer quantite) {

        if (quantite == null || quantite < 1) {

            throw new BusinessException(
                    "La quantité doit être supérieure à zéro."
            );
        }

        Long sejourId = consommationRepository
                .findSejourIdByConsommationId(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Consommation introuvable."
                        )
                );

        Sejour sejour = findSejourForUpdate(sejourId);

        verifierSejourActif(sejour);

        Consommation consommation = findEntityById(id);

        consommationMapper.updateQuantite(
                consommation,
                quantite
        );

        Consommation updatedConsommation =
                consommationRepository.save(consommation);

        return consommationMapper.toResponse(
                updatedConsommation
        );
    }
    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasRole('RECEPTIONNISTE')")
    public void delete(Long id) {

        Long sejourId = consommationRepository
                .findSejourIdByConsommationId(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Consommation introuvable."
                        )
                );

        Sejour sejour = findSejourForUpdate(sejourId);

        verifierSejourActif(sejour);

        Consommation consommation = findEntityById(id);

        consommationRepository.delete(consommation);
    }

    @PreAuthorize(
            "hasAnyRole('ADMIN', 'RECEPTIONNISTE', 'COMPTABLE', 'CLIENT')"
    )
    public BigDecimal calculerTotal(Long sejourId) {

        Sejour sejour = findSejourById(sejourId);

        verifierAccesSejour(sejour);

        return consommationRepository
                .calculerTotalConsommations(sejourId);
    }

    public List<ConsommationResponse> getByPeriode(
            LocalDateTime debut,
            LocalDateTime fin) {

        if (debut == null || fin == null) {

            throw new BusinessException(
                    "Les dates de début et de fin sont obligatoires."
            );
        }

        if (!fin.isAfter(debut)) {

            throw new BusinessException(
                    "La date de fin doit être supérieure "
                            + "à la date de début."
            );
        }

        return consommationRepository
                .trouverParPeriode(debut, fin)
                .stream()
                .map(consommationMapper::toResponse)
                .toList();
    }


    private Consommation findEntityById(Long id) {

        return consommationRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Consommation introuvable avec l'id : "
                                        + id
                        )
                );
    }


    private Sejour findSejourById(Long id) {

        return sejourRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Séjour introuvable avec l'id : " + id
                        )
                );
    }


    private Sejour findSejourForUpdate(Long id) {

        return sejourRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Séjour introuvable avec l'id : " + id
                        )
                );
    }


    private void verifierSejourActif(Sejour sejour) {

        if (sejour.getStatut() != StatutSejour.EN_COURS
                || sejour.getDateCheckOut() != null) {

            throw new BusinessException(
                    "Impossible de modifier les consommations "
                            + "d'un séjour terminé."
            );
        }
    }


    private void verifierDemande(
            ConsommationRequest demande) {

        if (demande == null) {

            throw new BusinessException(
                    "La consommation ne peut pas être vide."
            );
        }

        if (demande.getQuantite() == null
                || demande.getQuantite() < 1) {

            throw new BusinessException(
                    "La quantité doit être supérieure à zéro."
            );
        }

        boolean servicePresent =
                demande.getServiceId() != null;

        boolean paquetPresent =
                demande.getPaquetId() != null;

        if (servicePresent == paquetPresent) {

            throw new BusinessException(
                    "Veuillez sélectionner soit un service, "
                            + "soit un paquet."
            );
        }
    }


    private ServiceHotel findServiceDisponible(Long id) {

        ServiceHotel service = serviceHotelRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Service introuvable avec l'id : " + id
                        )
                );

        if (!Boolean.TRUE.equals(service.getActif())) {

            throw new BusinessException(
                    "Le service " + service.getNom()
                            + " est actuellement indisponible."
            );
        }

        return service;
    }


    private Paquet findPaquetDisponible(Long id) {

        Paquet paquet = paquetRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Paquet introuvable avec l'id : " + id
                        )
                );

        if (!Boolean.TRUE.equals(paquet.getActif())) {

            throw new BusinessException(
                    "Le paquet " + paquet.getNom()
                            + " est désactivé."
            );
        }

        List<PaquetService> composition =
                paquetServiceRepository
                        .trouverCompositionPaquet(id);

        if (composition.isEmpty()) {

            throw new BusinessException(
                    "Ce paquet ne contient aucun service."
            );
        }

        boolean serviceIndisponible = composition.stream()
                .anyMatch(association ->
                        !Boolean.TRUE.equals(
                                association.getService().getActif()
                        )
                );

        if (serviceIndisponible) {

            throw new BusinessException(
                    "Ce paquet contient un service indisponible."
            );
        }

        return paquet;
    }
    private void verifierAccesSejour(Sejour sejour) {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        boolean estClient = authentication
                .getAuthorities()
                .stream()
                .anyMatch(authority ->
                        "ROLE_CLIENT".equals(
                                authority.getAuthority()
                        )
                );

        if (estClient) {

            String emailConnecte = authentication.getName();

            Client client = sejour.getReservation()
                    .getClient();

            Utilisateur utilisateur = client.getUtilisateur();

            if (utilisateur == null
                    || !Boolean.TRUE.equals(utilisateur.getActif())
                    || !utilisateur.getEmail()
                    .equalsIgnoreCase(emailConnecte)) {

                throw new AccessDeniedException(
                        "Vous ne pouvez pas accéder "
                                + "au séjour d'un autre client."
                );
            }
        }
    }
}