package com.hotel.management.repository;

import com.hotel.management.entity.PaquetService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaquetServiceRepository
        extends JpaRepository<PaquetService, Long> {

    List<PaquetService> findByPaquet_Id(Long paquetId);

    List<PaquetService> findByService_Id(Long serviceId);
    Optional<PaquetService> findByPaquet_IdAndService_Id(
            Long paquetId,
            Long serviceId
    );
    boolean existsByPaquet_IdAndService_Id(
            Long paquetId,
            Long serviceId
    );
    boolean existsByService_Id(Long serviceId);

    boolean existsByPaquet_Id(Long paquetId);

    long countByPaquet_Id(Long paquetId);

    @Query("""
        SELECT ps
        FROM PaquetService ps
        JOIN FETCH ps.service
        WHERE ps.paquet.id = :paquetId
        """)
    List<PaquetService> trouverCompositionPaquet(
            @Param("paquetId") Long paquetId
    );
    @Query("""
        SELECT COALESCE(SUM(ps.service.prix * ps.quantite), 0)
        FROM PaquetService ps
        WHERE ps.paquet.id = :paquetId
        """)
    BigDecimal calculerPrixServices(
            @Param("paquetId") Long paquetId
    );
}