package com.hotel.management.repository;

import com.hotel.management.entity.Reservation;
import com.hotel.management.enums.StatutReservation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservationRepository
        extends JpaRepository<Reservation, Long> {

    List<Reservation> findByClient_Id(Long clientId);

    List<Reservation> findByChambre_Id(Long chambreId);

    List<Reservation> findByStatut(StatutReservation statut);

    List<Reservation> findByReceptionniste_Id(
            Long receptionnisteId
    );

    List<Reservation> findByDateArriveeAndStatut(
            LocalDate dateArrivee,
            StatutReservation statut
    );

    List<Reservation> findByDateDepartAndStatut(
            LocalDate dateDepart,
            StatutReservation statut
    );
    boolean existsByChambre_IdAndStatutAndDateDepartAfter(
            Long chambreId,
            StatutReservation statut,
            LocalDate date
    );
    long countByStatut(StatutReservation statut);

    boolean existsByClient_Id(Long clientId);

    boolean existsByChambre_Id(Long chambreId);

    long countByDateArriveeAndStatut(
            LocalDate dateArrivee,
            StatutReservation statut
    );

    long countByDateDepartAndStatut(
            LocalDate dateDepart,
            StatutReservation statut
    );

    @Query("""
        SELECT COUNT(r)
        FROM Reservation r
        WHERE r.chambre.id = :chambreId
        AND r.statut IN :statuts
        AND r.dateArrivee < :dateDepart
        AND r.dateDepart > :dateArrivee
        AND (:reservationId IS NULL
             OR r.id <> :reservationId)
        """)
    long compterConflits(
            @Param("chambreId") Long chambreId,
            @Param("dateArrivee") LocalDate dateArrivee,
            @Param("dateDepart") LocalDate dateDepart,
            @Param("statuts") List<StatutReservation> statuts,
            @Param("reservationId") Long reservationId
    );

    @Query("""
        SELECT r
        FROM Reservation r
        WHERE r.chambre.id = :chambreId
        AND r.statut = :statut
        AND r.dateArrivee < :dateDepart
        AND r.dateDepart > :dateArrivee
        AND r.id <> :reservationId
        """)
    List<Reservation> trouverReservationsEnConflit(
            @Param("chambreId") Long chambreId,
            @Param("dateArrivee") LocalDate dateArrivee,
            @Param("dateDepart") LocalDate dateDepart,
            @Param("statut") StatutReservation statut,
            @Param("reservationId") Long reservationId
    );
    @Query("""
    SELECT r.chambre.id
    FROM Reservation r
    WHERE r.id = :id
    """)
    Optional<Long> findChambreIdByReservationId(
            @Param("id") Long id
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT r
    FROM Reservation r
    WHERE r.id = :id
    """)
    Optional<Reservation> findByIdForUpdate(
            @Param("id") Long id
    );

}