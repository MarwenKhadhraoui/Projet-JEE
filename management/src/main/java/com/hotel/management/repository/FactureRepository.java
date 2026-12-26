package com.hotel.management.repository;

import com.hotel.management.entity.Facture;
import com.hotel.management.enums.StatutFacture;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FactureRepository
        extends JpaRepository<Facture, Long> {

    Optional<Facture> findByNumero(String numero);

    boolean existsByNumero(String numero);

    Optional<Facture> findBySejour_Id(Long sejourId);

    boolean existsBySejour_Id(Long sejourId);

    List<Facture> findByStatut(StatutFacture statut);

    List<Facture> findBySejour_Reservation_Client_Id(
            Long clientId
    );

    List<Facture> findAllByOrderByDateEmissionDesc();

    long countByStatut(StatutFacture statut);

    @Query("""
        SELECT DISTINCT f
        FROM Facture f
        LEFT JOIN FETCH f.lignes
        WHERE f.id = :id
        """)
    Optional<Facture> trouverFactureAvecLignes(
            @Param("id") Long id
    );

    @Query("""
        SELECT f
        FROM Facture f
        WHERE f.dateEmission >= :debut
        AND f.dateEmission < :fin
        ORDER BY f.dateEmission DESC
        """)
    List<Facture> trouverFacturesParPeriode(
            @Param("debut") LocalDateTime debut,
            @Param("fin") LocalDateTime fin
    );

    @Query("""
        SELECT COALESCE(SUM(f.montantTotal), 0)
        FROM Facture f
        WHERE f.dateEmission >= :debut
        AND f.dateEmission < :fin
        """)
    BigDecimal calculerChiffreAffaires(
            @Param("debut") LocalDateTime debut,
            @Param("fin") LocalDateTime fin
    );

    @Query("""
        SELECT COALESCE(SUM(f.montantTotal), 0)
        FROM Facture f
        WHERE f.statut = :statut
        AND f.datePaiement >= :debut
        AND f.datePaiement < :fin
        """)
    BigDecimal calculerMontantEncaisse(
            @Param("statut") StatutFacture statut,
            @Param("debut") LocalDateTime debut,
            @Param("fin") LocalDateTime fin
    );

    @Query("""
        SELECT COALESCE(SUM(f.montantTotal), 0)
        FROM Facture f
        WHERE f.statut = :statut
        """)
    BigDecimal calculerMontantParStatut(
            @Param("statut") StatutFacture statut
    );

    @Query("""
        SELECT MONTH(f.dateEmission),
               SUM(f.montantTotal)
        FROM Facture f
        WHERE YEAR(f.dateEmission) = :annee
        GROUP BY MONTH(f.dateEmission)
        ORDER BY MONTH(f.dateEmission)
        """)
    List<Object[]> calculerChiffreAffairesMensuel(
            @Param("annee") Integer annee
    );
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT f
    FROM Facture f
    WHERE f.id = :id
    """)
    Optional<Facture> findByIdForUpdate(
            @Param("id") Long id
    );
}
