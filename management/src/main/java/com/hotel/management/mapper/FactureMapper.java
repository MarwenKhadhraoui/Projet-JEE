package com.hotel.management.mapper;

import com.hotel.management.dto.response.FactureResponse;
import com.hotel.management.dto.response.LigneFactureResponse;
import com.hotel.management.entity.*;
import com.hotel.management.enums.StatutFacture;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class FactureMapper {

    private final LigneFactureMapper ligneFactureMapper;

    public Facture toEntity(
            Sejour sejour,
            String numero,
            List<LigneFacture> lignes) {

        BigDecimal montantTotal = lignes.stream()
                .map(LigneFacture::getSousTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Facture facture = Facture.builder()
                .numero(numero)
                .sejour(sejour)
                .montantTotal(montantTotal)
                .statut(StatutFacture.NON_PAYEE)
                .build();

        lignes.forEach(facture::ajouterLigne);

        return facture;
    }

    public FactureResponse toResponse(Facture facture) {

        Sejour sejour = facture.getSejour();

        Reservation reservation = sejour.getReservation();

        Client client = reservation.getClient();

        Chambre chambre = reservation.getChambre();

        List<LigneFactureResponse> lignes =
                facture.getLignes()
                        .stream()
                        .map(ligneFactureMapper::toResponse)
                        .toList();

        return FactureResponse.builder()

                .id(facture.getId())
                .numero(facture.getNumero())
                .dateEmission(facture.getDateEmission())
                .datePaiement(facture.getDatePaiement())
                .statut(facture.getStatut())

                .sejourId(sejour.getId())
                .reservationId(reservation.getId())
                .dateCheckIn(sejour.getDateCheckIn())
                .dateCheckOut(sejour.getDateCheckOut())

                .clientId(client.getId())
                .clientNom(client.getNom())
                .clientPrenom(client.getPrenom())

                .chambreNumero(chambre.getNumero())
                .categorieNom(chambre.getCategorie().getNom())

                .montantTotal(facture.getMontantTotal())

                .lignes(lignes)

                .build();
    }
}