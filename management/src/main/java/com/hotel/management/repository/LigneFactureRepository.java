package com.hotel.management.repository;

import com.hotel.management.entity.LigneFacture;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface LigneFactureRepository
        extends JpaRepository<LigneFacture, Long> {

    List<LigneFacture> findByFacture_Id(Long factureId);

    List<LigneFacture> findByFacture_IdOrderByIdAsc(
            Long factureId
    );

    long countByFacture_Id(Long factureId);

    boolean existsByFacture_Id(Long factureId);

    List<LigneFacture> findByDesignationContainingIgnoreCase(
            String designation
    );

    @Query("""
        SELECT COALESCE(SUM(l.sousTotal), 0)
        FROM LigneFacture l
        WHERE l.facture.id = :factureId
        """)
    BigDecimal calculerTotalLignes(
            @Param("factureId") Long factureId
    );

    @Query("""
        SELECT COALESCE(SUM(l.quantite * l.prixUnitaire), 0)
        FROM LigneFacture l
        WHERE l.facture.id = :factureId
        """)
    BigDecimal recalculerMontantFacture(
            @Param("factureId") Long factureId
    );
}