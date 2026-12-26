package com.hotel.management.repository;

import com.hotel.management.entity.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface CategorieRepository
        extends JpaRepository<Categorie, Long> {

    Optional<Categorie> findByNomIgnoreCase(String nom);

    boolean existsByNomIgnoreCase(String nom);

    boolean existsByNomIgnoreCaseAndIdNot(
            String nom, Long id
    );

    List<Categorie> findByCapaciteGreaterThanEqual(
            Integer capacite
    );

    List<Categorie> findByPrixNuitBetween(
            BigDecimal prixMin,
            BigDecimal prixMax
    );

    List<Categorie> findAllByOrderByPrixNuitAsc();
}