package com.hotel.management.repository;

import com.hotel.management.entity.Sejour;
import com.hotel.management.enums.StatutSejour;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.hotel.management.enums.EtatChambre;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SejourRepository
        extends JpaRepository<Sejour, Long> {

    Optional<Sejour> findByReservation_Id(Long reservationId);

    boolean existsByReservation_Id(Long reservationId);

    List<Sejour> findByStatut(StatutSejour statut);

    List<Sejour> findByReservation_Client_Id(Long clientId);

    List<Sejour> findByReservation_Client_IdAndStatut(
            Long clientId,
            StatutSejour statut
    );

    boolean existsByReservation_Chambre_IdAndStatut(
            Long chambreId,
            StatutSejour statut
    );

    long countByStatut(StatutSejour statut);

    @Query("""
        SELECT s FROM Sejour s
        WHERE s.dateCheckIn >= :debut
        AND s.dateCheckIn < :fin
        """)
    List<Sejour> rechercherCheckIn(
            @Param("debut") LocalDateTime debut,
            @Param("fin") LocalDateTime fin
    );

    @Query("""
        SELECT s FROM Sejour s
        WHERE s.dateCheckOut >= :debut
        AND s.dateCheckOut < :fin
        """)
    List<Sejour> rechercherCheckOut(
            @Param("debut") LocalDateTime debut,
            @Param("fin") LocalDateTime fin
    );

    @Query("""
        SELECT COUNT(DISTINCT s.reservation.chambre.id)
        FROM Sejour s
        WHERE s.statut = :statut
        """)
    long compterChambresOccupees(
            @Param("statut") StatutSejour statut
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT s FROM Sejour s
        WHERE s.id = :id
        """)
    Optional<Sejour> findByIdForUpdate(
            @Param("id") Long id
    );
    @Query("""
    SELECT s.reservation.chambre.id
    FROM Sejour s
    WHERE s.id = :id
    """)
    Optional<Long> findChambreIdBySejourId(
            @Param("id") Long id
    );
    @Query("""
    SELECT COUNT(DISTINCT s.reservation.chambre.id)
    FROM Sejour s
    WHERE s.statut = :statut
    AND s.reservation.chambre.etat = :etat
    """)
    long compterChambresOccupeesEnService(
            @Param("statut") StatutSejour statut,
            @Param("etat") EtatChambre etat
    );
}