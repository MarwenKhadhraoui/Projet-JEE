package com.hotel.management.service;

import com.hotel.management.dto.response.DashboardResponse;
import com.hotel.management.dto.response.RevenuMensuelResponse;
import com.hotel.management.dto.response.StatistiquePaquetResponse;
import com.hotel.management.dto.response.StatistiqueServiceResponse;

import com.hotel.management.enums.EtatChambre;
import com.hotel.management.enums.StatutFacture;
import com.hotel.management.enums.StatutReservation;
import com.hotel.management.enums.StatutSejour;

import com.hotel.management.exception.BusinessException;

import com.hotel.management.repository.ChambreRepository;
import com.hotel.management.repository.ClientRepository;
import com.hotel.management.repository.ConsommationRepository;
import com.hotel.management.repository.FactureRepository;
import com.hotel.management.repository.ReservationRepository;
import com.hotel.management.repository.SejourRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.time.LocalDate;
import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMIN')")
public class DashboardService {

    private final ChambreRepository chambreRepository;

    private final ClientRepository clientRepository;

    private final ReservationRepository reservationRepository;

    private final SejourRepository sejourRepository;

    private final ConsommationRepository consommationRepository;

    private final FactureRepository factureRepository;


    public DashboardResponse getDashboard() {

        LocalDate aujourdHui = LocalDate.now();

        long totalChambres = chambreRepository.count();

        long chambresEnService =
                chambreRepository.countByEtat(
                        EtatChambre.EN_SERVICE
                );

        long chambresEnMaintenance =
                chambreRepository.countByEtat(
                        EtatChambre.EN_MAINTENANCE
                );

        long chambresHorsService =
                chambreRepository.countByEtat(
                        EtatChambre.HORS_SERVICE
                );

        long chambresOccupees =
                sejourRepository.compterChambresOccupeesEnService(
                        StatutSejour.EN_COURS,
                        EtatChambre.EN_SERVICE
                );

        long chambresLibres =
                chambresEnService - chambresOccupees;

        double tauxOccupation = calculerPourcentageOccupation(
                chambresOccupees,
                chambresEnService
        );


        long totalClients = clientRepository.count();


        long totalReservations =
                reservationRepository.count();

        long reservationsEnAttente =
                reservationRepository.countByStatut(
                        StatutReservation.EN_ATTENTE
                );

        long reservationsConfirmees =
                reservationRepository.countByStatut(
                        StatutReservation.CONFIRMEE
                );

        long reservationsAnnulees =
                reservationRepository.countByStatut(
                        StatutReservation.ANNULEE
                );

        long reservationsRefusees =
                reservationRepository.countByStatut(
                        StatutReservation.REFUSEE
                );

        long reservationsEnCours =
                reservationRepository.countByStatut(
                        StatutReservation.EN_COURS
                );

        long reservationsTerminees =
                reservationRepository.countByStatut(
                        StatutReservation.TERMINEE
                );

        long sejoursEnCours =
                sejourRepository.countByStatut(
                        StatutSejour.EN_COURS
                );

        long arriveesDuJour =
                reservationRepository
                        .countByDateArriveeAndStatut(
                                aujourdHui,
                                StatutReservation.CONFIRMEE
                        );

        long departsDuJour =
                reservationRepository
                        .countByDateDepartAndStatut(
                                aujourdHui,
                                StatutReservation.EN_COURS
                        );


        long facturesPayees =
                factureRepository.countByStatut(
                        StatutFacture.PAYEE
                );

        long facturesNonPayees =
                factureRepository.countByStatut(
                        StatutFacture.NON_PAYEE
                );


        BigDecimal chiffreAffairesJour =
                calculerCAJour(aujourdHui);

        BigDecimal chiffreAffairesMois =
                calculerCAMois(aujourdHui);

        BigDecimal chiffreAffairesAnnee =
                calculerCAAnnee(aujourdHui);

        BigDecimal montantEncaisseMois =
                calculerEncaissementMois(aujourdHui);

        BigDecimal montantImpaye =
                factureRepository.calculerMontantParStatut(
                        StatutFacture.NON_PAYEE
                );


        return DashboardResponse.builder()

                .totalChambres(totalChambres)
                .chambresEnService(chambresEnService)
                .chambresOccupees(chambresOccupees)
                .chambresLibres(chambresLibres)
                .chambresEnMaintenance(chambresEnMaintenance)
                .chambresHorsService(chambresHorsService)
                .tauxOccupation(tauxOccupation)

                .totalClients(totalClients)

                .totalReservations(totalReservations)
                .reservationsEnAttente(reservationsEnAttente)
                .reservationsConfirmees(reservationsConfirmees)
                .reservationsAnnulees(reservationsAnnulees)
                .reservationsRefusees(reservationsRefusees)
                .reservationsEnCours(reservationsEnCours)
                .reservationsTerminees(reservationsTerminees)

                .sejoursEnCours(sejoursEnCours)
                .arriveesDuJour(arriveesDuJour)
                .departsDuJour(departsDuJour)

                .facturesPayees(facturesPayees)
                .facturesNonPayees(facturesNonPayees)
                .chiffreAffairesJour(chiffreAffairesJour)
                .chiffreAffairesMois(chiffreAffairesMois)
                .chiffreAffairesAnnee(chiffreAffairesAnnee)
                .montantEncaisseMois(montantEncaisseMois)
                .montantImpaye(montantImpaye)

                .servicesPopulaires(getServicesPopulaires())
                .paquetsPopulaires(getPaquetsPopulaires())
                .revenusMensuels(
                        getRevenusMensuels(aujourdHui.getYear())
                )

                .build();
    }

    public Double calculerTauxOccupation() {

        long chambresEnService =
                chambreRepository.countByEtat(
                        EtatChambre.EN_SERVICE
                );

        long chambresOccupees =
                sejourRepository.compterChambresOccupeesEnService(
                        StatutSejour.EN_COURS,
                        EtatChambre.EN_SERVICE
                );

        return calculerPourcentageOccupation(
                chambresOccupees,
                chambresEnService
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'COMPTABLE')")
    public List<RevenuMensuelResponse> getRevenusMensuels(
            Integer annee) {

        if (annee == null || annee < 1000 || annee > 9999) {

            throw new BusinessException(
                    "L'année demandée est invalide."
            );
        }

        List<Object[]> resultats =
                factureRepository
                        .calculerChiffreAffairesMensuel(annee);

        Map<Integer, BigDecimal> revenusParMois =
                new HashMap<>();

        for (Object[] ligne : resultats) {

            Integer mois = ((Number) ligne[0]).intValue();

            BigDecimal montant = (BigDecimal) ligne[1];

            revenusParMois.put(mois, montant);
        }

        List<RevenuMensuelResponse> revenus =
                new ArrayList<>();

        for (int mois = 1; mois <= 12; mois++) {

            BigDecimal montant = revenusParMois.getOrDefault(
                    mois,
                    BigDecimal.ZERO
            );

            RevenuMensuelResponse response =
                    RevenuMensuelResponse.builder()
                            .mois(mois)
                            .montant(montant)
                            .build();

            revenus.add(response);
        }

        return revenus;
    }


    public List<StatistiqueServiceResponse>
    getServicesPopulaires() {

        List<Object[]> resultats =
                consommationRepository
                        .trouverServicesPlusConsommes();

        return resultats.stream()
                .map(ligne ->
                        StatistiqueServiceResponse.builder()
                                .serviceNom(
                                        (String) ligne[0]
                                )
                                .quantiteTotale(
                                        ((Number) ligne[1]).longValue()
                                )
                                .montantTotal(
                                        (BigDecimal) ligne[2]
                                )
                                .build()
                )
                .toList();
    }


    public List<StatistiquePaquetResponse>
    getPaquetsPopulaires() {

        List<Object[]> resultats =
                consommationRepository
                        .trouverPaquetsPlusConsommes();

        return resultats.stream()
                .map(ligne ->
                        StatistiquePaquetResponse.builder()
                                .paquetNom(
                                        (String) ligne[0]
                                )
                                .quantiteTotale(
                                        ((Number) ligne[1]).longValue()
                                )
                                .montantTotal(
                                        (BigDecimal) ligne[2]
                                )
                                .build()
                )
                .toList();
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'COMPTABLE')")
    public BigDecimal getChiffreAffairesJour() {

        return calculerCAJour(LocalDate.now());
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'COMPTABLE')")
    public BigDecimal getChiffreAffairesMois() {

        return calculerCAMois(LocalDate.now());
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'COMPTABLE')")
    public BigDecimal getChiffreAffairesAnnee() {

        return calculerCAAnnee(LocalDate.now());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'COMPTABLE')")
    public BigDecimal getMontantEncaisseMois() {

        return calculerEncaissementMois(LocalDate.now());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'COMPTABLE')")
    public BigDecimal getMontantImpaye() {

        return factureRepository.calculerMontantParStatut(
                StatutFacture.NON_PAYEE
        );
    }


    private double calculerPourcentageOccupation(
            long chambresOccupees,
            long chambresEnService) {

        if (chambresEnService == 0) {

            return 0.0;
        }

        BigDecimal taux = BigDecimal.valueOf(chambresOccupees)
                .multiply(BigDecimal.valueOf(100))
                .divide(
                        BigDecimal.valueOf(chambresEnService),
                        2,
                        RoundingMode.HALF_UP
                );

        return taux.doubleValue();
    }

    private BigDecimal calculerCAJour(LocalDate date) {

        LocalDateTime debut = date.atStartOfDay();

        LocalDateTime fin =
                date.plusDays(1).atStartOfDay();

        return factureRepository.calculerChiffreAffaires(
                debut,
                fin
        );
    }

    private BigDecimal calculerCAMois(LocalDate date) {

        LocalDate premierJour = date.withDayOfMonth(1);

        LocalDateTime debut =
                premierJour.atStartOfDay();

        LocalDateTime fin =
                premierJour.plusMonths(1).atStartOfDay();

        return factureRepository.calculerChiffreAffaires(
                debut,
                fin
        );
    }

    private BigDecimal calculerCAAnnee(LocalDate date) {

        LocalDate premierJour = date.withDayOfYear(1);

        LocalDateTime debut =
                premierJour.atStartOfDay();

        LocalDateTime fin =
                premierJour.plusYears(1).atStartOfDay();

        return factureRepository.calculerChiffreAffaires(
                debut,
                fin
        );
    }
    private BigDecimal calculerEncaissementMois(
            LocalDate date) {

        LocalDate premierJour = date.withDayOfMonth(1);

        LocalDateTime debut =
                premierJour.atStartOfDay();

        LocalDateTime fin =
                premierJour.plusMonths(1).atStartOfDay();

        return factureRepository.calculerMontantEncaisse(
                StatutFacture.PAYEE,
                debut,
                fin
        );
    }
}