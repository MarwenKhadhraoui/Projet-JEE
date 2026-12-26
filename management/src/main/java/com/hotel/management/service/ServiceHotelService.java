package com.hotel.management.service;

import com.hotel.management.dto.request.ServiceHotelRequest;
import com.hotel.management.dto.response.ServiceHotelResponse;

import com.hotel.management.entity.ServiceHotel;

import com.hotel.management.exception.BusinessException;
import com.hotel.management.exception.DuplicateResourceException;
import com.hotel.management.exception.ResourceNotFoundException;

import com.hotel.management.mapper.ServiceHotelMapper;

import com.hotel.management.repository.ConsommationRepository;
import com.hotel.management.repository.PaquetServiceRepository;
import com.hotel.management.repository.ServiceHotelRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMIN')")
public class ServiceHotelService {

    private final ServiceHotelRepository serviceHotelRepository;

    private final PaquetServiceRepository paquetServiceRepository;

    private final ConsommationRepository consommationRepository;

    private final ServiceHotelMapper serviceHotelMapper;

    @Transactional
    public ServiceHotelResponse create(
            ServiceHotelRequest request) {

        String nom = request.getNom().trim();

        if (serviceHotelRepository.existsByNomIgnoreCase(nom)) {

            throw new DuplicateResourceException(
                    "Le service " + nom + " existe déjà."
            );
        }

        verifierPrix(request.getPrix());

        ServiceHotel service = serviceHotelMapper.toEntity(request);

        ServiceHotel savedService =
                serviceHotelRepository.save(service);

        return serviceHotelMapper.toResponse(savedService);
    }

    public List<ServiceHotelResponse> getAll() {

        return serviceHotelRepository.findAll()
                .stream()
                .map(serviceHotelMapper::toResponse)
                .toList();
    }

    public ServiceHotelResponse getById(Long id) {

        ServiceHotel service = findEntityById(id);

        return serviceHotelMapper.toResponse(service);
    }

    @PreAuthorize(
            "hasAnyRole('ADMIN', 'RECEPTIONNISTE', 'CLIENT')"
    )
    public List<ServiceHotelResponse> getServicesDisponibles() {

        return serviceHotelRepository
                .findByActifTrueOrderByPrixAsc()
                .stream()
                .map(serviceHotelMapper::toResponse)
                .toList();
    }

    public List<ServiceHotelResponse> getServicesInactifs() {

        return serviceHotelRepository.findByActifFalse()
                .stream()
                .map(serviceHotelMapper::toResponse)
                .toList();
    }


    public List<ServiceHotelResponse> getByNom(String nom) {

        if (nom == null || nom.isBlank()) {

            throw new BusinessException(
                    "Le nom du service est obligatoire."
            );
        }

        return serviceHotelRepository
                .findByNomContainingIgnoreCase(nom.trim())
                .stream()
                .map(serviceHotelMapper::toResponse)
                .toList();
    }

    @PreAuthorize(
            "hasAnyRole('ADMIN', 'RECEPTIONNISTE', 'CLIENT')"
    )
    public List<ServiceHotelResponse> getByPrix(
            BigDecimal prixMin,
            BigDecimal prixMax) {

        if (prixMin == null || prixMax == null) {

            throw new BusinessException(
                    "Les deux prix sont obligatoires."
            );
        }

        if (prixMin.compareTo(BigDecimal.ZERO) < 0
                || prixMax.compareTo(BigDecimal.ZERO) < 0) {

            throw new BusinessException(
                    "Les prix ne peuvent pas être négatifs."
            );
        }

        if (prixMin.compareTo(prixMax) > 0) {

            throw new BusinessException(
                    "Le prix minimum ne peut pas dépasser "
                            + "le prix maximum."
            );
        }

        return serviceHotelRepository
                .findByActifTrueAndPrixBetween(prixMin, prixMax)
                .stream()
                .map(serviceHotelMapper::toResponse)
                .toList();
    }


    @Transactional
    public ServiceHotelResponse update(
            Long id,
            ServiceHotelRequest request) {

        ServiceHotel service = findEntityById(id);

        String nom = request.getNom().trim();

        if (serviceHotelRepository
                .existsByNomIgnoreCaseAndIdNot(nom, id)) {

            throw new DuplicateResourceException(
                    "Un autre service possède déjà ce nom."
            );
        }

        verifierPrix(request.getPrix());

        serviceHotelMapper.updateEntity(service, request);

        ServiceHotel updatedService =
                serviceHotelRepository.save(service);

        return serviceHotelMapper.toResponse(updatedService);
    }
    @Transactional
    public ServiceHotelResponse activer(Long id) {

        ServiceHotel service = findEntityById(id);

        if (Boolean.TRUE.equals(service.getActif())) {

            throw new BusinessException(
                    "Ce service est déjà actif."
            );
        }

        service.setActif(true);

        return serviceHotelMapper.toResponse(
                serviceHotelRepository.save(service)
        );
    }
    @Transactional
    public ServiceHotelResponse desactiver(Long id) {

        ServiceHotel service = findEntityById(id);

        if (Boolean.FALSE.equals(service.getActif())) {

            throw new BusinessException(
                    "Ce service est déjà désactivé."
            );
        }

        service.setActif(false);

        return serviceHotelMapper.toResponse(
                serviceHotelRepository.save(service)
        );
    }
    @Transactional
    public void delete(Long id) {

        ServiceHotel service = findEntityById(id);

        if (consommationRepository.existsByService_Id(id)) {

            throw new BusinessException(
                    "Ce service possède un historique "
                            + "de consommations. Veuillez le désactiver."
            );
        }

        if (paquetServiceRepository.existsByService_Id(id)) {

            throw new BusinessException(
                    "Ce service appartient à un ou plusieurs paquets."
            );
        }

        serviceHotelRepository.delete(service);
    }


    private ServiceHotel findEntityById(Long id) {

        return serviceHotelRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Service introuvable avec l'id : " + id
                        )
                );
    }


    private void verifierPrix(BigDecimal prix) {

        if (prix == null
                || prix.compareTo(BigDecimal.ZERO) <= 0) {

            throw new BusinessException(
                    "Le prix doit être strictement positif."
            );
        }
    }
}