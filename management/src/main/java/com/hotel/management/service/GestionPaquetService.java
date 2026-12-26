package com.hotel.management.service;

import com.hotel.management.dto.request.PaquetRequest;
import com.hotel.management.dto.request.PaquetServiceRequest;
import com.hotel.management.dto.response.PaquetResponse;

import com.hotel.management.entity.Paquet;
import com.hotel.management.entity.PaquetService;
import com.hotel.management.entity.ServiceHotel;

import com.hotel.management.exception.BusinessException;
import com.hotel.management.exception.DuplicateResourceException;
import com.hotel.management.exception.ResourceNotFoundException;

import com.hotel.management.mapper.PaquetMapper;
import com.hotel.management.mapper.PaquetServiceMapper;

import com.hotel.management.repository.ConsommationRepository;
import com.hotel.management.repository.PaquetRepository;
import com.hotel.management.repository.PaquetServiceRepository;
import com.hotel.management.repository.ServiceHotelRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMIN')")
public class GestionPaquetService {

    private final PaquetRepository paquetRepository;

    private final PaquetServiceRepository paquetServiceRepository;

    private final ServiceHotelRepository serviceHotelRepository;

    private final ConsommationRepository consommationRepository;

    private final PaquetMapper paquetMapper;

    private final PaquetServiceMapper paquetServiceMapper;

    @Transactional
    public PaquetResponse create(PaquetRequest request) {

        String nom = request.getNom().trim();

        if (paquetRepository.existsByNomIgnoreCase(nom)) {

            throw new DuplicateResourceException(
                    "Le paquet " + nom + " existe déjà."
            );
        }

        verifierPrix(request.getPrix());

        Map<Long, ServiceHotel> services =
                verifierEtChargerServices(request.getServices());

        Paquet paquet = paquetMapper.toEntity(request);

        Paquet savedPaquet = paquetRepository.save(paquet);

        List<PaquetService> composition = new ArrayList<>();

        for (PaquetServiceRequest serviceRequest
                : request.getServices()) {

            ServiceHotel service = services.get(
                    serviceRequest.getServiceId()
            );

            PaquetService association =
                    paquetServiceMapper.toEntity(
                            serviceRequest,
                            savedPaquet,
                            service
                    );

            composition.add(association);
        }

        List<PaquetService> savedComposition =
                paquetServiceRepository.saveAll(composition);

        return paquetMapper.toResponse(
                savedPaquet,
                savedComposition
        );
    }

    public List<PaquetResponse> getAll() {

        return paquetRepository.findAll()
                .stream()
                .map(this::convertirEnResponse)
                .toList();
    }

    public PaquetResponse getById(Long id) {

        Paquet paquet = findEntityById(id);

        return convertirEnResponse(paquet);
    }


    @PreAuthorize(
            "hasAnyRole('ADMIN', 'RECEPTIONNISTE', 'CLIENT')"
    )
    public List<PaquetResponse> getPaquetsDisponibles() {

        return paquetRepository.trouverPaquetsDisponibles()
                .stream()
                .map(this::convertirEnResponse)
                .toList();
    }


    public List<PaquetResponse> getByNom(String nom) {

        if (nom == null || nom.isBlank()) {

            throw new BusinessException(
                    "Le nom du paquet est obligatoire."
            );
        }

        return paquetRepository
                .findByNomContainingIgnoreCase(nom.trim())
                .stream()
                .map(this::convertirEnResponse)
                .toList();
    }

    @Transactional
    public PaquetResponse update(
            Long id,
            PaquetRequest request) {

        Paquet paquet = findEntityById(id);

        String nom = request.getNom().trim();

        if (paquetRepository
                .existsByNomIgnoreCaseAndIdNot(nom, id)) {

            throw new DuplicateResourceException(
                    "Un autre paquet possède déjà ce nom."
            );
        }

        verifierPrix(request.getPrix());

        Map<Long, ServiceHotel> services =
                verifierEtChargerServices(request.getServices());

        paquetMapper.updateEntity(paquet, request);

        List<PaquetService> ancienneComposition =
                paquetServiceRepository
                        .trouverCompositionPaquet(id);

        Map<Long, PaquetService> associationsExistantes =
                new HashMap<>();

        for (PaquetService association : ancienneComposition) {

            associationsExistantes.put(
                    association.getService().getId(),
                    association
            );
        }

        List<PaquetService> nouvelleComposition =
                new ArrayList<>();

        for (PaquetServiceRequest serviceRequest
                : request.getServices()) {

            Long serviceId = serviceRequest.getServiceId();

            PaquetService association =
                    associationsExistantes.remove(serviceId);

            if (association != null) {

                paquetServiceMapper.updateEntity(
                        association,
                        serviceRequest
                );

            } else {

                ServiceHotel service = services.get(serviceId);

                association = paquetServiceMapper.toEntity(
                        serviceRequest,
                        paquet,
                        service
                );
            }

            nouvelleComposition.add(association);
        }

        if (!associationsExistantes.isEmpty()) {

            paquetServiceRepository.deleteAll(
                    associationsExistantes.values()
            );
        }

        Paquet updatedPaquet = paquetRepository.save(paquet);

        List<PaquetService> savedComposition =
                paquetServiceRepository.saveAll(
                        nouvelleComposition
                );

        return paquetMapper.toResponse(
                updatedPaquet,
                savedComposition
        );
    }


    @Transactional
    public PaquetResponse activer(Long id) {

        Paquet paquet = findEntityById(id);

        if (Boolean.TRUE.equals(paquet.getActif())) {

            throw new BusinessException(
                    "Ce paquet est déjà actif."
            );
        }

        List<PaquetService> composition =
                paquetServiceRepository
                        .trouverCompositionPaquet(id);

        if (composition.isEmpty()) {

            throw new BusinessException(
                    "Impossible d'activer un paquet vide."
            );
        }

        boolean serviceInactif = composition.stream()
                .anyMatch(association ->
                        !Boolean.TRUE.equals(
                                association.getService().getActif()
                        )
                );

        if (serviceInactif) {

            throw new BusinessException(
                    "Ce paquet contient des services désactivés."
            );
        }

        paquet.setActif(true);

        return paquetMapper.toResponse(
                paquetRepository.save(paquet),
                composition
        );
    }


    @Transactional
    public PaquetResponse desactiver(Long id) {

        Paquet paquet = findEntityById(id);

        if (Boolean.FALSE.equals(paquet.getActif())) {

            throw new BusinessException(
                    "Ce paquet est déjà désactivé."
            );
        }

        paquet.setActif(false);

        return convertirEnResponse(
                paquetRepository.save(paquet)
        );
    }


    @Transactional
    public void delete(Long id) {

        Paquet paquet = findEntityById(id);

        if (consommationRepository.existsByPaquet_Id(id)) {

            throw new BusinessException(
                    "Ce paquet possède un historique "
                            + "de consommations. Veuillez le désactiver."
            );
        }

        List<PaquetService> composition =
                paquetServiceRepository.findByPaquet_Id(id);

        paquetServiceRepository.deleteAll(composition);

        paquetServiceRepository.flush();

        paquetRepository.delete(paquet);
    }


    private Paquet findEntityById(Long id) {

        return paquetRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Paquet introuvable avec l'id : " + id
                        )
                );
    }

    private void verifierPrix(BigDecimal prix) {

        if (prix == null
                || prix.compareTo(BigDecimal.ZERO) <= 0) {

            throw new BusinessException(
                    "Le prix du paquet doit être positif."
            );
        }
    }

    private Map<Long, ServiceHotel> verifierEtChargerServices(
            List<PaquetServiceRequest> demandes) {

        if (demandes == null || demandes.isEmpty()) {

            throw new BusinessException(
                    "Un paquet doit contenir au moins un service."
            );
        }

        Map<Long, ServiceHotel> services = new HashMap<>();

        for (PaquetServiceRequest demande : demandes) {

            if (demande == null
                    || demande.getServiceId() == null) {

                throw new BusinessException(
                        "L'identifiant du service est obligatoire."
                );
            }

            Long serviceId = demande.getServiceId();

            if (services.containsKey(serviceId)) {

                throw new DuplicateResourceException(
                        "Le service avec l'id " + serviceId
                                + " apparaît plusieurs fois dans le paquet."
                );
            }
            if (demande.getQuantite() == null
                    || demande.getQuantite() < 1) {

                throw new BusinessException(
                        "La quantité doit être supérieure à zéro."
                );
            }
            ServiceHotel service = serviceHotelRepository
                    .findById(serviceId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Service introuvable avec l'id : "
                                            + serviceId
                            )
                    );

            // Vérifier la disponibilité
            if (!Boolean.TRUE.equals(service.getActif())) {

                throw new BusinessException(
                        "Le service " + service.getNom()
                                + " est désactivé."
                );
            }

            services.put(serviceId, service);
        }
        return services;
    }
    private PaquetResponse convertirEnResponse(Paquet paquet) {

        List<PaquetService> composition =
                paquetServiceRepository
                        .trouverCompositionPaquet(
                                paquet.getId()
                        );

        return paquetMapper.toResponse(
                paquet,
                composition
        );
    }
}