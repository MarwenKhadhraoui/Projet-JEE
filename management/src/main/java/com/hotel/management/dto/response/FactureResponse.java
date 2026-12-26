package com.hotel.management.dto.response;

import com.hotel.management.enums.StatutFacture;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FactureResponse {

    private Long id;

    private String numero;

    private LocalDateTime dateEmission;

    private LocalDateTime datePaiement;

    private StatutFacture statut;

    private Long sejourId;

    private Long reservationId;

    private LocalDateTime dateCheckIn;

    private LocalDateTime dateCheckOut;

    private Long clientId;

    private String clientNom;

    private String clientPrenom;

    private String chambreNumero;

    private String categorieNom;

    private BigDecimal montantTotal;

    private List<LigneFactureResponse> lignes;
}