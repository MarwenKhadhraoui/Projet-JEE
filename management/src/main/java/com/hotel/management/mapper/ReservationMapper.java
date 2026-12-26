package com.hotel.management.mapper;

import com.hotel.management.dto.request.ReservationRequest;
import com.hotel.management.dto.response.ReservationResponse;
import com.hotel.management.entity.*;
import com.hotel.management.enums.StatutReservation;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;

@Component
public class ReservationMapper {

    public Reservation toEntity(
            ReservationRequest request,
            Client client,
            Chambre chambre,
            Utilisateur receptionniste) {

        return Reservation.builder()
                .dateArrivee(request.getDateArrivee())
                .dateDepart(request.getDateDepart())
                .nombrePersonnes(request.getNombrePersonnes())
                .prixNuit(chambre.getCategorie().getPrixNuit())
                .statut(StatutReservation.EN_ATTENTE)
                .client(client)
                .chambre(chambre)
                .receptionniste(receptionniste)
                .build();
    }

    public ReservationResponse toResponse(
            Reservation reservation) {

        Client client = reservation.getClient();

        Chambre chambre = reservation.getChambre();

        Utilisateur receptionniste =
                reservation.getReceptionniste();

        long nombreNuits = ChronoUnit.DAYS.between(
                reservation.getDateArrivee(),
                reservation.getDateDepart()
        );

        BigDecimal montantEstime =
                reservation.getPrixNuit()
                        .multiply(BigDecimal.valueOf(nombreNuits));

        return ReservationResponse.builder()
                .id(reservation.getId())
                .dateArrivee(reservation.getDateArrivee())
                .dateDepart(reservation.getDateDepart())
                .dateCreation(reservation.getDateCreation())
                .nombrePersonnes(reservation.getNombrePersonnes())
                .statut(reservation.getStatut())

                .prixNuit(reservation.getPrixNuit())
                .nombreNuits(nombreNuits)
                .montantEstime(montantEstime)

                .clientId(client.getId())
                .clientNom(client.getNom())
                .clientPrenom(client.getPrenom())

                .chambreId(chambre.getId())
                .chambreNumero(chambre.getNumero())
                .categorieNom(chambre.getCategorie().getNom())

                .receptionnisteId(receptionniste.getId())
                .receptionnisteNom(receptionniste.getNom())
                .receptionnistePrenom(receptionniste.getPrenom())

                .build();
    }

    public void updateEntity(
            Reservation reservation,
            ReservationRequest request,
            Client client,
            Chambre chambre) {

        reservation.setDateArrivee(request.getDateArrivee());
        reservation.setDateDepart(request.getDateDepart());
        reservation.setNombrePersonnes(
                request.getNombrePersonnes()
        );

        reservation.setClient(client);
        reservation.setChambre(chambre);
    }
}