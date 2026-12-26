package com.hotel.management.controller;

import com.hotel.management.dto.response.DashboardResponse;
import com.hotel.management.dto.response.RevenuMensuelResponse;
import com.hotel.management.dto.response.StatistiquePaquetResponse;
import com.hotel.management.dto.response.StatistiqueServiceResponse;

import com.hotel.management.service.DashboardService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final DashboardService dashboardService;

    @GetMapping
    public ResponseEntity<DashboardResponse> getDashboard() {

        return ResponseEntity.ok(
                dashboardService.getDashboard()
        );
    }

    @GetMapping("/taux-occupation")
    public ResponseEntity<Double> calculerTauxOccupation() {

        return ResponseEntity.ok(
                dashboardService.calculerTauxOccupation()
        );
    }

    @GetMapping("/revenus-mensuels")
    public ResponseEntity<List<RevenuMensuelResponse>>
    getRevenusMensuels(
            @RequestParam Integer annee
    ) {

        return ResponseEntity.ok(
                dashboardService.getRevenusMensuels(annee)
        );
    }

    @GetMapping("/services-populaires")
    public ResponseEntity<List<StatistiqueServiceResponse>>
    getServicesPopulaires() {

        return ResponseEntity.ok(
                dashboardService.getServicesPopulaires()
        );
    }

    @GetMapping("/paquets-populaires")
    public ResponseEntity<List<StatistiquePaquetResponse>>
    getPaquetsPopulaires() {

        return ResponseEntity.ok(
                dashboardService.getPaquetsPopulaires()
        );
    }

    @GetMapping("/chiffre-affaires/jour")
    public ResponseEntity<BigDecimal> getChiffreAffairesJour() {

        return ResponseEntity.ok(
                dashboardService.getChiffreAffairesJour()
        );
    }

    @GetMapping("/chiffre-affaires/mois")
    public ResponseEntity<BigDecimal> getChiffreAffairesMois() {

        return ResponseEntity.ok(
                dashboardService.getChiffreAffairesMois()
        );
    }

    @GetMapping("/chiffre-affaires/annee")
    public ResponseEntity<BigDecimal> getChiffreAffairesAnnee() {

        return ResponseEntity.ok(
                dashboardService.getChiffreAffairesAnnee()
        );
    }

    @GetMapping("/montant-encaisse/mois")
    public ResponseEntity<BigDecimal> getMontantEncaisseMois() {

        return ResponseEntity.ok(
                dashboardService.getMontantEncaisseMois()
        );
    }

    @GetMapping("/montant-impaye")
    public ResponseEntity<BigDecimal> getMontantImpaye() {

        return ResponseEntity.ok(
                dashboardService.getMontantImpaye()
        );
    }
}