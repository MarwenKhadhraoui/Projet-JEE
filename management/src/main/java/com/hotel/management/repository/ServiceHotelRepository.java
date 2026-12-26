package com.hotel.management.repository;

import com.hotel.management.entity.ServiceHotel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceHotelRepository
        extends JpaRepository<ServiceHotel, Long> {

    Optional<ServiceHotel> findByNomIgnoreCase(String nom);

    boolean existsByNomIgnoreCase(String nom);

    boolean existsByNomIgnoreCaseAndIdNot(
            String nom, Long id
    );

    List<ServiceHotel> findByActifTrue();

    List<ServiceHotel> findByActifFalse();

    List<ServiceHotel> findByNomContainingIgnoreCase(
            String nom
    );

    List<ServiceHotel> findByActifTrueAndPrixBetween(
            BigDecimal prixMin,
            BigDecimal prixMax
    );

    List<ServiceHotel> findByActifTrueOrderByPrixAsc();

    long countByActifTrue();
}