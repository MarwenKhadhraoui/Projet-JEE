package com.hotel.management.repository;

import com.hotel.management.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClientRepository
        extends JpaRepository<Client, Long> {

    Optional<Client> findByCin(String cin);

    boolean existsByCin(String cin);

    List<Client> findByNomContainingIgnoreCase(String nom);

    boolean existsByCinAndIdNot(String cin, Long id);

    List<Client> findByPrenomContainingIgnoreCase(String prenom);

    List<Client> findByTelephone(String telephone);

    Optional<Client> findByUtilisateur_Id(Long utilisateurId);

    boolean existsByUtilisateur_Id(Long utilisateurId);
}