package com.hotel.management.dto.response;

import com.hotel.management.enums.StatutReservation;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationResponse {

    private Long id;

    private LocalDate dateArrivee;

    private LocalDate dateDepart;

    private LocalDateTime dateCreation;

    private Integer nombrePersonnes;

    private StatutReservation statut;

    private BigDecimal prixNuit;

    private Long nombreNuits;

    private BigDecimal montantEstime;

    private Long clientId;

    private String clientNom;

    private String clientPrenom;

    private Long chambreId;

    private String chambreNumero;

    private String categorieNom;

    private Long receptionnisteId;

    private String receptionnisteNom;

    private String receptionnistePrenom;
}