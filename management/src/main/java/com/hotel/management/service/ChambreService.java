package com.hotel.management.service;

import com.hotel.management.dto.request.ChambreRequest;
import com.hotel.management.dto.response.ChambreResponse;

import com.hotel.management.entity.Categorie;
import com.hotel.management.entity.Chambre;

import com.hotel.management.enums.EtatChambre;
import com.hotel.management.enums.StatutReservation;
import com.hotel.management.enums.StatutSejour;

import com.hotel.management.exception.BusinessException;
import com.hotel.management.exception.DuplicateResourceException;
import com.hotel.management.exception.ResourceNotFoundException;

import com.hotel.management.mapper.ChambreMapper;

import com.hotel.management.repository.CategorieRepository;
import com.hotel.management.repository.ChambreRepository;
import com.hotel.management.repository.ReservationRepository;
import com.hotel.management.repository.SejourRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChambreService {

    private final ChambreRepository chambreRepository;

    private final CategorieRepository categorieRepository;

    private final ReservationRepository reservationRepository;

    private final SejourRepository sejourRepository;

    private final ChambreMapper chambreMapper;


    @Transactional
    public ChambreResponse create(ChambreRequest request) {

        String numero = request.getNumero().trim();

        if (chambreRepository.existsByNumero(numero)) {

            throw new DuplicateResourceException(
                    "La chambre numéro " + numero + " existe déjà."
            );
        }

        Categorie categorie = findCategorieById(
                request.getCategorieId()
        );

        Chambre chambre = chambreMapper.toEntity(
                request,
                categorie
        );

        Chambre savedChambre = chambreRepository.save(chambre);

        return chambreMapper.toResponse(savedChambre);
    }



    public List<ChambreResponse> getAll() {

        return chambreRepository.findAll()
                .stream()
                .map(chambreMapper::toResponse)
                .toList();
    }

    public ChambreResponse getById(Long id) {

        Chambre chambre = findEntityById(id);

        return chambreMapper.toResponse(chambre);
    }


    public ChambreResponse getByNumero(String numero) {

        if (numero == null || numero.isBlank()) {

            throw new BusinessException(
                    "Le numéro de chambre est obligatoire."
            );
        }

        Chambre chambre = chambreRepository
                .findByNumero(numero.trim())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "La chambre numéro "
                                        + numero + " est introuvable."
                        )
                );

        return chambreMapper.toResponse(chambre);
    }

    @Transactional
    public ChambreResponse update(
            Long id,
            ChambreRequest request) {

        Chambre chambre = findEntityForUpdate(id);

        String numero = request.getNumero().trim();

        if (chambreRepository.existsByNumeroAndIdNot(
                numero, id)) {

            throw new DuplicateResourceException(
                    "Ce numéro de chambre est déjà utilisé."
            );
        }

        Categorie categorie = findCategorieById(
                request.getCategorieId()
        );

        if (!chambre.getCategorie().getId()
                .equals(categorie.getId())) {

            verifierAbsenceEngagements(id);
        }

        verifierChangementEtat(chambre, request.getEtat());

        chambreMapper.updateEntity(
                chambre,
                request,
                categorie
        );

        Chambre updatedChambre =
                chambreRepository.save(chambre);

        return chambreMapper.toResponse(updatedChambre);
    }

    @Transactional
    public void delete(Long id) {

        Chambre chambre = findEntityForUpdate(id);

        if (reservationRepository.existsByChambre_Id(id)) {

            throw new BusinessException(
                    "Impossible de supprimer cette chambre "
                            + "car elle possède un historique de réservations."
            );
        }

        chambreRepository.delete(chambre);
    }

    public List<ChambreResponse> getByEtage(Integer etage) {

        if (etage == null || etage < 0) {

            throw new BusinessException(
                    "Le numéro d'étage est invalide."
            );
        }

        return chambreRepository.findByEtage(etage)
                .stream()
                .map(chambreMapper::toResponse)
                .toList();
    }

    public List<ChambreResponse> getByEtat(
            EtatChambre etat) {

        return chambreRepository.findByEtat(etat)
                .stream()
                .map(chambreMapper::toResponse)
                .toList();
    }


    public List<ChambreResponse> getByCategorie(
            Long categorieId) {

        findCategorieById(categorieId);

        return chambreRepository
                .findByCategorie_Id(categorieId)
                .stream()
                .map(chambreMapper::toResponse)
                .toList();
    }

    @Transactional
    public ChambreResponse changerEtat(
            Long id,
            EtatChambre nouvelEtat) {

        Chambre chambre = findEntityForUpdate(id);

        verifierChangementEtat(chambre, nouvelEtat);

        chambre.setEtat(nouvelEtat);

        return chambreMapper.toResponse(
                chambreRepository.save(chambre)
        );
    }

    public List<ChambreResponse> getChambresDisponibles(
            LocalDate dateArrivee,
            LocalDate dateDepart,
            Integer nombrePersonnes) {

        if (dateArrivee == null || dateDepart == null) {

            throw new BusinessException(
                    "Les dates d'arrivée et de départ "
                            + "sont obligatoires."
            );
        }

        if (dateArrivee.isBefore(LocalDate.now())) {

            throw new BusinessException(
                    "La date d'arrivée ne peut pas être "
                            + "dans le passé."
            );
        }

        if (!dateDepart.isAfter(dateArrivee)) {

            throw new BusinessException(
                    "La date de départ doit être supérieure "
                            + "à la date d'arrivée."
            );
        }

        if (nombrePersonnes == null || nombrePersonnes < 1) {

            throw new BusinessException(
                    "Le nombre de personnes doit être "
                            + "supérieur à zéro."
            );
        }

        List<StatutReservation> statutsBloquants = List.of(
                StatutReservation.CONFIRMEE,
                StatutReservation.EN_COURS
        );

        return chambreRepository.trouverChambresDisponibles(
                        dateArrivee,
                        dateDepart,
                        nombrePersonnes,
                        EtatChambre.EN_SERVICE,
                        statutsBloquants
                )
                .stream()
                .map(chambreMapper::toResponse)
                .toList();
    }

    private Chambre findEntityById(Long id) {

        return chambreRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Chambre introuvable avec l'id : " + id
                        )
                );
    }

    private Chambre findEntityForUpdate(Long id) {

        return chambreRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Chambre introuvable avec l'id : " + id
                        )
                );
    }
    private Categorie findCategorieById(Long id) {

        return categorieRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Catégorie introuvable avec l'id : " + id
                        )
                );
    }
    private void verifierChangementEtat(
            Chambre chambre,
            EtatChambre nouvelEtat) {

        if (nouvelEtat == null) {

            throw new BusinessException(
                    "L'état de la chambre est obligatoire."
            );
        }

        if (chambre.getEtat() == nouvelEtat) {
            return;
        }

        if (nouvelEtat == EtatChambre.EN_MAINTENANCE
                || nouvelEtat == EtatChambre.HORS_SERVICE) {

            verifierAbsenceEngagements(chambre.getId());
        }
    }


    private void verifierAbsenceEngagements(Long chambreId) {

        boolean occupee = sejourRepository
                .existsByReservation_Chambre_IdAndStatut(
                        chambreId,
                        StatutSejour.EN_COURS
                );

        if (occupee) {

            throw new BusinessException(
                    "Cette chambre est actuellement occupée."
            );
        }

        boolean reservationConfirmee = reservationRepository
                .existsByChambre_IdAndStatutAndDateDepartAfter(
                        chambreId,
                        StatutReservation.CONFIRMEE,
                        LocalDate.now()
                );

        if (reservationConfirmee) {

            throw new BusinessException(
                    "Cette chambre possède des réservations "
                            + "confirmées en cours ou à venir."
            );
        }
    }
}