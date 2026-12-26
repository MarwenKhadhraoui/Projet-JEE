package com.hotel.management.repository;

import com.hotel.management.entity.Paquet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaquetRepository
        extends JpaRepository<Paquet, Long> {

    Optional<Paquet> findByNomIgnoreCase(String nom);

    boolean existsByNomIgnoreCase(String nom);

    boolean existsByNomIgnoreCaseAndIdNot(
            String nom, Long id
    );

    List<Paquet> findByActifTrue();

    List<Paquet> findByActifFalse();

    List<Paquet> findByNomContainingIgnoreCase(
            String nom
    );

    List<Paquet> findByPrixBetween(
            BigDecimal prixMin,
            BigDecimal prixMax
    );

    long countByActifTrue();

    @Query("""
        SELECT p
        FROM Paquet p
        WHERE p.actif = true

        AND EXISTS (
            SELECT ps.id
            FROM PaquetService ps
            WHERE ps.paquet = p
        )

        AND NOT EXISTS (
            SELECT ps.id
            FROM PaquetService ps
            WHERE ps.paquet = p
            AND ps.service.actif = false
        )

        ORDER BY p.prix ASC
        """)
    List<Paquet> trouverPaquetsDisponibles();
}