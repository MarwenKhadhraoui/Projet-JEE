package com.hotel.management.repository;

import com.hotel.management.entity.Consommation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ConsommationRepository
        extends JpaRepository<Consommation, Long> {

    List<Consommation> findBySejour_Id(Long sejourId);

    List<Consommation> findBySejour_IdOrderByDateConsommationDesc(
            Long sejourId
    );

    List<Consommation> findBySejour_Reservation_Client_Id(
            Long clientId
    );

    List<Consommation> findByService_Id(Long serviceId);

    List<Consommation> findByPaquet_Id(Long paquetId);

    boolean existsByService_Id(Long serviceId);

    boolean existsByPaquet_Id(Long paquetId);

    long countBySejour_Id(Long sejourId);

    @Query("""
        SELECT c
        FROM Consommation c
        LEFT JOIN FETCH c.service
        LEFT JOIN FETCH c.paquet
        WHERE c.sejour.id = :sejourId
        ORDER BY c.dateConsommation ASC
        """)
    List<Consommation> trouverDetailsConsommations(
            @Param("sejourId") Long sejourId
    );

    @Query("""
        SELECT COALESCE(SUM(c.prixUnitaire * c.quantite), 0)
        FROM Consommation c
        WHERE c.sejour.id = :sejourId
        """)
    BigDecimal calculerTotalConsommations(
            @Param("sejourId") Long sejourId
    );

    @Query("""
        SELECT c
        FROM Consommation c
        WHERE c.dateConsommation >= :debut
        AND c.dateConsommation < :fin
        ORDER BY c.dateConsommation DESC
        """)
    List<Consommation> trouverParPeriode(
            @Param("debut") LocalDateTime debut,
            @Param("fin") LocalDateTime fin
    );

    @Query("""
        SELECT COALESCE(SUM(c.prixUnitaire * c.quantite), 0)
        FROM Consommation c
        WHERE c.dateConsommation >= :debut
        AND c.dateConsommation < :fin
        """)
    BigDecimal calculerTotalParPeriode(
            @Param("debut") LocalDateTime debut,
            @Param("fin") LocalDateTime fin
    );

    @Query("""
        SELECT c.service.nom,
               SUM(c.quantite),
               SUM(c.quantite * c.prixUnitaire)
        FROM Consommation c
        WHERE c.service IS NOT NULL
        GROUP BY c.service.id, c.service.nom
        ORDER BY SUM(c.quantite) DESC
        """)
    List<Object[]> trouverServicesPlusConsommes();

    @Query("""
        SELECT c.paquet.nom,
               SUM(c.quantite),
               SUM(c.quantite * c.prixUnitaire)
        FROM Consommation c
        WHERE c.paquet IS NOT NULL
        GROUP BY c.paquet.id, c.paquet.nom
        ORDER BY SUM(c.quantite) DESC
        """)
    List<Object[]> trouverPaquetsPlusConsommes();
    @Query("""
    SELECT c.sejour.id
    FROM Consommation c
    WHERE c.id = :id
    """)
    Optional<Long> findSejourIdByConsommationId(
            @Param("id") Long id
    );
}