package com.hotel.management.repository;

import com.hotel.management.entity.Chambre;
import com.hotel.management.enums.EtatChambre;
import com.hotel.management.enums.StatutReservation;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ChambreRepository
        extends JpaRepository<Chambre, Long> {

    Optional<Chambre> findByNumero(String numero);

    boolean existsByNumero(String numero);

    boolean existsByNumeroAndIdNot(String numero, Long id);

    List<Chambre> findByEtage(Integer etage);

    List<Chambre> findByEtat(EtatChambre etat);

    List<Chambre> findByCategorie_Id(Long categorieId);

    boolean existsByCategorie_Id(Long categorieId);

    List<Chambre> findByCategorie_IdAndEtat(
            Long categorieId,
            EtatChambre etat
    );

    long countByEtat(EtatChambre etat);

    @Query("""
        SELECT c
        FROM Chambre c
        WHERE c.etat = :etat
        AND c.categorie.capacite >= :nombrePersonnes
        AND NOT EXISTS (
            SELECT r.id
            FROM Reservation r
            WHERE r.chambre = c
            AND r.statut IN :statuts
            AND r.dateArrivee < :dateDepart
            AND r.dateDepart > :dateArrivee
        )
        ORDER BY c.categorie.prixNuit ASC
        """)
    List<Chambre> trouverChambresDisponibles(
            @Param("dateArrivee") LocalDate dateArrivee,
            @Param("dateDepart") LocalDate dateDepart,
            @Param("nombrePersonnes") Integer nombrePersonnes,
            @Param("etat") EtatChambre etat,
            @Param("statuts") List<StatutReservation> statuts
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT c FROM Chambre c
        WHERE c.id = :id
        """)
    Optional<Chambre> findByIdForUpdate(
            @Param("id") Long id
    );
}