package com.hotel.management.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardResponse {

    // Statistiques des chambres
    private Long totalChambres;

    private Long chambresEnService;

    private Long chambresOccupees;

    private Long chambresEnMaintenance;

    private Long chambresHorsService;

    private Double tauxOccupation;

    // Statistiques des clients
    private Long totalClients;

    // Statistiques des réservations
    private Long totalReservations;

    private Long reservationsEnAttente;

    private Long reservationsConfirmees;

    private Long reservationsAnnulees;

    private Long reservationsRefusees;

    private Long reservationsTerminees;

    private Long sejoursEnCours;

    private Long arriveesDuJour;

    private Long departsDuJour;

    private BigDecimal chiffreAffairesJour;

    private BigDecimal chiffreAffairesMois;

    private BigDecimal chiffreAffairesAnnee;

    private BigDecimal montantEncaisseMois;

    private BigDecimal montantImpaye;
    
    private Long chambresLibres;

    private Long reservationsEnCours;

    private Long facturesPayees;

    private Long facturesNonPayees;

    private List<StatistiqueServiceResponse> servicesPopulaires;

    private List<StatistiquePaquetResponse> paquetsPopulaires;

    private List<RevenuMensuelResponse> revenusMensuels;
}