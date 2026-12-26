package com.hotel.management.service;

import com.hotel.management.dto.request.ReservationRequest;
import com.hotel.management.dto.response.ReservationResponse;

import com.hotel.management.entity.Chambre;
import com.hotel.management.entity.Client;
import com.hotel.management.entity.Reservation;
import com.hotel.management.entity.Utilisateur;

import com.hotel.management.enums.EtatChambre;
import com.hotel.management.enums.Role;
import com.hotel.management.enums.StatutReservation;

import com.hotel.management.exception.BusinessException;
import com.hotel.management.exception.ChambreIndisponibleException;
import com.hotel.management.exception.ResourceNotFoundException;

import com.hotel.management.mapper.ReservationMapper;

import com.hotel.management.repository.ChambreRepository;
import com.hotel.management.repository.ClientRepository;
import com.hotel.management.repository.ReservationRepository;
import com.hotel.management.repository.UtilisateurRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONNISTE')")
public class ReservationService {

    private final ReservationRepository reservationRepository;

    private final ChambreRepository chambreRepository;

    private final ClientRepository clientRepository;

    private final UtilisateurRepository utilisateurRepository;

    private final ReservationMapper reservationMapper;

    private static final List<StatutReservation> STATUTS_BLOQUANTS =
            List.of(
                    StatutReservation.CONFIRMEE,
                    StatutReservation.EN_COURS
            );


    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasRole('RECEPTIONNISTE')")
    public ReservationResponse create(ReservationRequest request) {

        verifierDates(
                request.getDateArrivee(),
                request.getDateDepart()
        );

        Client client = findClientById(request.getClientId());

        Chambre chambre = findChambreForUpdate(
                request.getChambreId()
        );

        verifierChambre(
                chambre,
                request.getNombrePersonnes()
        );

        verifierDisponibilite(
                chambre,
                request.getDateArrivee(),
                request.getDateDepart(),
                null
        );

        Utilisateur receptionniste = getReceptionnisteConnecte();

        Reservation reservation = reservationMapper.toEntity(
                request,
                client,
                chambre,
                receptionniste
        );

        Reservation savedReservation =
                reservationRepository.save(reservation);

        return reservationMapper.toResponse(savedReservation);
    }


    public List<ReservationResponse> getAll() {

        return reservationRepository.findAll()
                .stream()
                .map(reservationMapper::toResponse)
                .toList();
    }

    public ReservationResponse getById(Long id) {

        Reservation reservation = findEntityById(id);

        return reservationMapper.toResponse(reservation);
    }

    public List<ReservationResponse> getByClient(Long clientId) {

        findClientById(clientId);

        return reservationRepository.findByClient_Id(clientId)
                .stream()
                .map(reservationMapper::toResponse)
                .toList();
    }

    public List<ReservationResponse> getByChambre(Long chambreId) {

        if (!chambreRepository.existsById(chambreId)) {

            throw new ResourceNotFoundException(
                    "Chambre introuvable avec l'id : " + chambreId
            );
        }

        return reservationRepository.findByChambre_Id(chambreId)
                .stream()
                .map(reservationMapper::toResponse)
                .toList();
    }


    public List<ReservationResponse> getByStatut(
            StatutReservation statut) {

        return reservationRepository.findByStatut(statut)
                .stream()
                .map(reservationMapper::toResponse)
                .toList();
    }


    public List<ReservationResponse> getByReceptionniste(
            Long receptionnisteId) {

        if (!utilisateurRepository.existsById(receptionnisteId)) {

            throw new ResourceNotFoundException(
                    "Réceptionniste introuvable."
            );
        }

        return reservationRepository
                .findByReceptionniste_Id(receptionnisteId)
                .stream()
                .map(reservationMapper::toResponse)
                .toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasRole('RECEPTIONNISTE')")
    public ReservationResponse update(
            Long id,
            ReservationRequest request) {

        verifierDates(
                request.getDateArrivee(),
                request.getDateDepart()
        );

        Long ancienneChambreId = reservationRepository
                .findChambreIdByReservationId(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Réservation introuvable."
                        )
                );

        Long nouvelleChambreId = request.getChambreId();

        Long premierId = Math.min(
                ancienneChambreId,
                nouvelleChambreId
        );

        Long secondId = Math.max(
                ancienneChambreId,
                nouvelleChambreId
        );

        Chambre premiereChambre = findChambreForUpdate(premierId);

        Chambre secondeChambre = premierId.equals(secondId)
                ? premiereChambre
                : findChambreForUpdate(secondId);

        Chambre nouvelleChambre =
                nouvelleChambreId.equals(premierId)
                        ? premiereChambre
                        : secondeChambre;

        Reservation reservation = reservationRepository
                .findByIdForUpdate(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Réservation introuvable."
                        )
                );

        if (!reservation.getChambre().getId()
                .equals(ancienneChambreId)) {

            throw new BusinessException(
                    "La réservation a été modifiée simultanément. "
                            + "Veuillez actualiser les données."
            );
        }

        if (reservation.getStatut() != StatutReservation.EN_ATTENTE
                && reservation.getStatut()
                != StatutReservation.CONFIRMEE) {

            throw new BusinessException(
                    "Cette réservation ne peut plus être modifiée."
            );
        }

        Client client = findClientById(request.getClientId());

        verifierChambre(
                nouvelleChambre,
                request.getNombrePersonnes()
        );

        verifierDisponibilite(
                nouvelleChambre,
                request.getDateArrivee(),
                request.getDateDepart(),
                id
        );

        if (!ancienneChambreId.equals(nouvelleChambreId)) {

            reservation.setPrixNuit(
                    nouvelleChambre.getCategorie().getPrixNuit()
            );
        }

        reservationMapper.updateEntity(
                reservation,
                request,
                client,
                nouvelleChambre
        );

        Reservation updatedReservation =
                reservationRepository.save(reservation);

        if (updatedReservation.getStatut()
                == StatutReservation.CONFIRMEE) {

            refuserReservationsEnConflit(updatedReservation);
        }

        return reservationMapper.toResponse(updatedReservation);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasRole('RECEPTIONNISTE')")
    public ReservationResponse confirmer(Long id) {

        Reservation reservation = findReservationForUpdate(id);

        if (reservation.getStatut()
                != StatutReservation.EN_ATTENTE) {

            throw new BusinessException(
                    "Seule une réservation en attente "
                            + "peut être confirmée."
            );
        }

        Chambre chambre = reservation.getChambre();

        verifierDates(
                reservation.getDateArrivee(),
                reservation.getDateDepart()
        );

        verifierChambre(
                chambre,
                reservation.getNombrePersonnes()
        );

        verifierDisponibilite(
                chambre,
                reservation.getDateArrivee(),
                reservation.getDateDepart(),
                reservation.getId()
        );

        reservation.setStatut(StatutReservation.CONFIRMEE);

        reservationRepository.save(reservation);

        // Refuser automatiquement les demandes en conflit
        refuserReservationsEnConflit(reservation);

        return reservationMapper.toResponse(reservation);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasRole('RECEPTIONNISTE')")
    public ReservationResponse annuler(Long id) {

        Reservation reservation = findReservationForUpdate(id);

        StatutReservation statut = reservation.getStatut();

        if (statut != StatutReservation.EN_ATTENTE
                && statut != StatutReservation.CONFIRMEE) {

            throw new BusinessException(
                    "Seule une réservation en attente "
                            + "ou confirmée peut être annulée."
            );
        }

        reservation.setStatut(StatutReservation.ANNULEE);

        Reservation updatedReservation =
                reservationRepository.save(reservation);

        return reservationMapper.toResponse(updatedReservation);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasRole('RECEPTIONNISTE')")
    public ReservationResponse refuser(Long id) {

        Reservation reservation = findReservationForUpdate(id);

        if (reservation.getStatut()
                != StatutReservation.EN_ATTENTE) {

            throw new BusinessException(
                    "Seule une réservation en attente "
                            + "peut être refusée."
            );
        }

        reservation.setStatut(StatutReservation.REFUSEE);

        Reservation updatedReservation =
                reservationRepository.save(reservation);

        return reservationMapper.toResponse(updatedReservation);
    }

    public List<ReservationResponse> getArriveesDuJour() {

        return reservationRepository
                .findByDateArriveeAndStatut(
                        LocalDate.now(),
                        StatutReservation.CONFIRMEE
                )
                .stream()
                .map(reservationMapper::toResponse)
                .toList();
    }


    public List<ReservationResponse> getDepartsDuJour() {

        return reservationRepository
                .findByDateDepartAndStatut(
                        LocalDate.now(),
                        StatutReservation.EN_COURS
                )
                .stream()
                .map(reservationMapper::toResponse)
                .toList();
    }

    private Reservation findEntityById(Long id) {

        return reservationRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Réservation introuvable avec l'id : "
                                        + id
                        )
                );
    }


    private Client findClientById(Long id) {

        return clientRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Client introuvable avec l'id : " + id
                        )
                );
    }

    private Chambre findChambreForUpdate(Long id) {

        return chambreRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Chambre introuvable avec l'id : " + id
                        )
                );
    }

    private Reservation findReservationForUpdate(Long id) {

        Long chambreId = reservationRepository
                .findChambreIdByReservationId(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Réservation introuvable."
                        )
                );

        findChambreForUpdate(chambreId);

        Reservation reservation = reservationRepository
                .findByIdForUpdate(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Réservation introuvable."
                        )
                );

        if (!reservation.getChambre().getId().equals(chambreId)) {

            throw new BusinessException(
                    "La réservation a été modifiée simultanément. "
                            + "Veuillez réessayer."
            );
        }

        return reservation;
    }

    private void verifierDates(
            LocalDate dateArrivee,
            LocalDate dateDepart) {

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
    }

    private void verifierChambre(
            Chambre chambre,
            Integer nombrePersonnes) {

        if (chambre.getEtat() != EtatChambre.EN_SERVICE) {

            throw new ChambreIndisponibleException(
                    "La chambre " + chambre.getNumero()
                            + " n'est pas en service."
            );
        }

        if (nombrePersonnes == null || nombrePersonnes < 1) {

            throw new BusinessException(
                    "Le nombre de personnes doit être positif."
            );
        }

        Integer capacite = chambre.getCategorie().getCapacite();

        if (nombrePersonnes > capacite) {

            throw new BusinessException(
                    "La capacité maximale de cette chambre est de "
                            + capacite + " personne(s)."
            );
        }
    }

    private void verifierDisponibilite(
            Chambre chambre,
            LocalDate dateArrivee,
            LocalDate dateDepart,
            Long reservationId) {

        long conflits = reservationRepository.compterConflits(
                chambre.getId(),
                dateArrivee,
                dateDepart,
                STATUTS_BLOQUANTS,
                reservationId
        );

        if (conflits > 0) {

            throw new ChambreIndisponibleException(
                    "La chambre " + chambre.getNumero()
                            + " est déjà réservée pour cette période."
            );
        }
    }

    private void refuserReservationsEnConflit(
            Reservation reservation) {

        List<Reservation> reservationsEnConflit =
                reservationRepository
                        .trouverReservationsEnConflit(
                                reservation.getChambre().getId(),
                                reservation.getDateArrivee(),
                                reservation.getDateDepart(),
                                StatutReservation.EN_ATTENTE,
                                reservation.getId()
                        );

        reservationsEnConflit.forEach(
                r -> r.setStatut(StatutReservation.REFUSEE)
        );

        reservationRepository.saveAll(reservationsEnConflit);
    }

    private Utilisateur getReceptionnisteConnecte() {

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

        if (utilisateur.getRole() != Role.RECEPTIONNISTE) {

            throw new AccessDeniedException(
                    "Seul un réceptionniste peut "
                            + "enregistrer une réservation."
            );
        }

        return utilisateur;
    }
}