package com.hotel.management.mapper;

import com.hotel.management.dto.response.SejourResponse;
import com.hotel.management.entity.*;
import com.hotel.management.enums.StatutSejour;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class SejourMapper {

    public Sejour toEntity(
            Reservation reservation,
            LocalDateTime dateCheckIn) {

        return Sejour.builder()
                .reservation(reservation)
                .dateCheckIn(dateCheckIn)
                .statut(StatutSejour.EN_COURS)
                .build();
    }

    public SejourResponse toResponse(
            Sejour sejour,
            BigDecimal totalConsommations) {

        Reservation reservation = sejour.getReservation();

        Client client = reservation.getClient();

        Chambre chambre = reservation.getChambre();

        return SejourResponse.builder()

                .id(sejour.getId())
                .reservationId(reservation.getId())
                .dateCheckIn(sejour.getDateCheckIn())
                .dateCheckOut(sejour.getDateCheckOut())
                .statut(sejour.getStatut())

                .dateArriveePrevue(reservation.getDateArrivee())
                .dateDepartPrevue(reservation.getDateDepart())

                .clientId(client.getId())
                .clientNom(client.getNom())
                .clientPrenom(client.getPrenom())

                .chambreId(chambre.getId())
                .chambreNumero(chambre.getNumero())
                .categorieNom(chambre.getCategorie().getNom())

                .prixNuit(reservation.getPrixNuit())
                .totalConsommations(totalConsommations)

                .build();
    }
}