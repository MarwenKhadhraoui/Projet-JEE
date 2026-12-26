package com.hotel.management.dto.response;

import com.hotel.management.enums.StatutSejour;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SejourResponse {

    private Long id;

    private Long reservationId;

    private LocalDateTime dateCheckIn;

    private LocalDateTime dateCheckOut;

    private StatutSejour statut;

    private LocalDate dateArriveePrevue;

    private LocalDate dateDepartPrevue;

    private Long clientId;

    private String clientNom;

    private String clientPrenom;

    private Long chambreId;

    private String chambreNumero;

    private String categorieNom;

    private BigDecimal prixNuit;

    private BigDecimal totalConsommations;
}