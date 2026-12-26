package com.hotel.management.service;

import com.hotel.management.dto.response.FactureResponse;
import com.hotel.management.dto.response.SejourResponse;

import com.hotel.management.entity.Chambre;
import com.hotel.management.entity.Reservation;
import com.hotel.management.entity.Sejour;

import com.hotel.management.enums.EtatChambre;
import com.hotel.management.enums.StatutReservation;
import com.hotel.management.enums.StatutSejour;

import com.hotel.management.exception.BusinessException;
import com.hotel.management.exception.ChambreIndisponibleException;
import com.hotel.management.exception.ResourceNotFoundException;

import com.hotel.management.mapper.SejourMapper;

import com.hotel.management.repository.ChambreRepository;
import com.hotel.management.repository.ClientRepository;
import com.hotel.management.repository.ConsommationRepository;
import com.hotel.management.repository.ReservationRepository;
import com.hotel.management.repository.SejourRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONNISTE')")
public class SejourService {

    private final SejourRepository sejourRepository;

    private final ReservationRepository reservationRepository;

    private final ChambreRepository chambreRepository;

    private final ClientRepository clientRepository;

    private final ConsommationRepository consommationRepository;

    private final SejourMapper sejourMapper;

    private final FactureService factureService;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasRole('RECEPTIONNISTE')")
    public SejourResponse checkIn(Long reservationId) {

        Long chambreId = reservationRepository
                .findChambreIdByReservationId(reservationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Réservation introuvable."
                        )
                );

        Chambre chambre = chambreRepository
                .findByIdForUpdate(chambreId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Chambre introuvable."
                        )
                );

        Reservation reservation = reservationRepository
                .findByIdForUpdate(reservationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Réservation introuvable."
                        )
                );

        if (!reservation.getChambre().getId().equals(chambreId)) {

            throw new BusinessException(
                    "La réservation a été modifiée. "
                            + "Veuillez actualiser les données."
            );
        }

        if (sejourRepository.existsByReservation_Id(
                reservationId)) {

            throw new BusinessException(
                    "Le check-in a déjà été effectué "
                            + "pour cette réservation."
            );
        }

        if (reservation.getStatut()
                != StatutReservation.CONFIRMEE) {

            throw new BusinessException(
                    "Seule une réservation confirmée "
                            + "peut faire l'objet d'un check-in."
            );
        }
        LocalDateTime maintenant = LocalDateTime.now();

        LocalDate aujourdHui = maintenant.toLocalDate();

        if (aujourdHui.isBefore(reservation.getDateArrivee())) {

            throw new BusinessException(
                    "La date d'arrivée prévue "
                            + "n'est pas encore atteinte."
            );
        }

        if (!aujourdHui.isBefore(reservation.getDateDepart())) {

            throw new BusinessException(
                    "La période de réservation est expirée."
            );
        }
        if (chambre.getEtat() != EtatChambre.EN_SERVICE) {

            throw new ChambreIndisponibleException(
                    "La chambre " + chambre.getNumero()
                            + " n'est pas en service."
            );
        }
        boolean chambreOccupee = sejourRepository
                .existsByReservation_Chambre_IdAndStatut(
                        chambreId,
                        StatutSejour.EN_COURS
                );

        if (chambreOccupee) {

            throw new ChambreIndisponibleException(
                    "La chambre " + chambre.getNumero()
                            + " est actuellement occupée."
            );
        }

        Sejour sejour = sejourMapper.toEntity(
                reservation,
                maintenant
        );

        reservation.setStatut(
                StatutReservation.EN_COURS
        );

        reservationRepository.save(reservation);

        Sejour savedSejour = sejourRepository.save(sejour);

        return sejourMapper.toResponse(
                savedSejour,
                BigDecimal.ZERO
        );
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasRole('RECEPTIONNISTE')")
    public FactureResponse checkOut(Long sejourId) {

        Long chambreId = sejourRepository
                .findChambreIdBySejourId(sejourId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Séjour introuvable."
                        )
                );

        chambreRepository.findByIdForUpdate(chambreId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Chambre introuvable."
                        )
                );

        Sejour sejour = sejourRepository
                .findByIdForUpdate(sejourId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Séjour introuvable."
                        )
                );

        if (sejour.getStatut() != StatutSejour.EN_COURS) {

            throw new BusinessException(
                    "Ce séjour est déjà terminé."
            );
        }

        Reservation reservation = sejour.getReservation();

        if (!reservation.getChambre().getId().equals(chambreId)) {

            throw new BusinessException(
                    "La chambre associée au séjour a changé."
            );
        }

        if (reservation.getStatut()
                != StatutReservation.EN_COURS) {

            throw new BusinessException(
                    "La réservation associée "
                            + "n'est pas en cours."
            );
        }

        LocalDateTime maintenant = LocalDateTime.now();

        if (maintenant.isBefore(sejour.getDateCheckIn())) {

            throw new BusinessException(
                    "La date de départ est invalide."
            );
        }

        sejour.setDateCheckOut(maintenant);

        sejour.setStatut(StatutSejour.TERMINE);

        reservation.setStatut(
                StatutReservation.TERMINEE
        );

        reservationRepository.save(reservation);

        sejourRepository.save(sejour);

        return factureService.genererFacture(sejour);
    }

    public List<SejourResponse> getAll() {

        return sejourRepository.findAll()
                .stream()
                .map(this::convertirEnResponse)
                .toList();
    }

    public SejourResponse getById(Long id) {

        Sejour sejour = findEntityById(id);

        return convertirEnResponse(sejour);
    }

    public SejourResponse getByReservation(
            Long reservationId) {

        Sejour sejour = sejourRepository
                .findByReservation_Id(reservationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Aucun séjour trouvé "
                                        + "pour cette réservation."
                        )
                );

        return convertirEnResponse(sejour);
    }

    public List<SejourResponse> getByClient(Long clientId) {

        if (!clientRepository.existsById(clientId)) {

            throw new ResourceNotFoundException(
                    "Client introuvable avec l'id : " + clientId
            );
        }

        return sejourRepository
                .findByReservation_Client_Id(clientId)
                .stream()
                .map(this::convertirEnResponse)
                .toList();
    }

    public List<SejourResponse> getByStatut(
            StatutSejour statut) {

        return sejourRepository.findByStatut(statut)
                .stream()
                .map(this::convertirEnResponse)
                .toList();
    }


    public List<SejourResponse> getSejoursEnCours() {

        return sejourRepository
                .findByStatut(StatutSejour.EN_COURS)
                .stream()
                .map(this::convertirEnResponse)
                .toList();
    }

    public List<SejourResponse> getCheckInDuJour() {

        LocalDate aujourdHui = LocalDate.now();

        LocalDateTime debut =
                aujourdHui.atStartOfDay();

        LocalDateTime fin =
                aujourdHui.plusDays(1).atStartOfDay();

        return sejourRepository
                .rechercherCheckIn(debut, fin)
                .stream()
                .map(this::convertirEnResponse)
                .toList();
    }

    public List<SejourResponse> getCheckOutDuJour() {

        LocalDate aujourdHui = LocalDate.now();

        LocalDateTime debut =
                aujourdHui.atStartOfDay();

        LocalDateTime fin =
                aujourdHui.plusDays(1).atStartOfDay();

        return sejourRepository
                .rechercherCheckOut(debut, fin)
                .stream()
                .map(this::convertirEnResponse)
                .toList();
    }

    private Sejour findEntityById(Long id) {

        return sejourRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Séjour introuvable avec l'id : " + id
                        )
                );
    }
    private SejourResponse convertirEnResponse(Sejour sejour) {

        BigDecimal totalConsommations =
                consommationRepository
                        .calculerTotalConsommations(
                                sejour.getId()
                        );

        return sejourMapper.toResponse(
                sejour,
                totalConsommations
        );
    }
}