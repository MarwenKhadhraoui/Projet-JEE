package com.hotel.management.service;

import com.hotel.management.dto.response.FactureResponse;

import com.hotel.management.entity.Consommation;
import com.hotel.management.entity.Facture;
import com.hotel.management.entity.LigneFacture;
import com.hotel.management.entity.Reservation;
import com.hotel.management.entity.Sejour;

import com.hotel.management.enums.StatutFacture;
import com.hotel.management.enums.StatutSejour;

import com.hotel.management.exception.BusinessException;
import com.hotel.management.exception.DuplicateResourceException;
import com.hotel.management.exception.ResourceNotFoundException;

import com.hotel.management.mapper.FactureMapper;
import com.hotel.management.mapper.LigneFactureMapper;

import com.hotel.management.repository.ClientRepository;
import com.hotel.management.repository.ConsommationRepository;
import com.hotel.management.repository.FactureRepository;
import com.hotel.management.repository.LigneFactureRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@PreAuthorize(
        "hasAnyRole('ADMIN', 'RECEPTIONNISTE', 'COMPTABLE')"
)
public class FactureService {

    private final FactureRepository factureRepository;

    private final LigneFactureRepository ligneFactureRepository;

    private final ConsommationRepository consommationRepository;

    private final ClientRepository clientRepository;

    private final FactureMapper factureMapper;

    private final LigneFactureMapper ligneFactureMapper;


    @Transactional(propagation = Propagation.MANDATORY)
    @PreAuthorize("hasRole('RECEPTIONNISTE')")
    public FactureResponse genererFacture(Sejour sejour) {

        if (sejour.getStatut() != StatutSejour.TERMINE
                || sejour.getDateCheckOut() == null) {

            throw new BusinessException(
                    "Le séjour doit être terminé "
                            + "avant la facturation."
            );
        }

        if (factureRepository.existsBySejour_Id(sejour.getId())) {

            throw new DuplicateResourceException(
                    "Une facture existe déjà pour ce séjour."
            );
        }

        Reservation reservation = sejour.getReservation();

        long nombreNuits = ChronoUnit.DAYS.between(
                reservation.getDateArrivee(),
                reservation.getDateDepart()
        );

        if (nombreNuits <= 0) {

            throw new BusinessException(
                    "Le nombre de nuitées est invalide."
            );
        }

        List<LigneFacture> lignes = new ArrayList<>();

        LigneFacture ligneHebergement =
                ligneFactureMapper.creerLigneHebergement(
                        reservation,
                        Math.toIntExact(nombreNuits)
                );

        lignes.add(ligneHebergement);

        List<Consommation> consommations =
                consommationRepository
                        .trouverDetailsConsommations(
                                sejour.getId()
                        );

        for (Consommation consommation : consommations) {

            LigneFacture ligneConsommation =
                    ligneFactureMapper.creerLigneConsommation(
                            consommation
                    );

            lignes.add(ligneConsommation);
        }

        String numero = genererNumeroFacture();

        Facture facture = factureMapper.toEntity(
                sejour,
                numero,
                lignes
        );

        if (facture.getMontantTotal()
                .compareTo(BigDecimal.ZERO) <= 0) {

            throw new BusinessException(
                    "Le montant de la facture doit être positif."
            );
        }

        Facture savedFacture =
                factureRepository.saveAndFlush(facture);

        return factureMapper.toResponse(savedFacture);
    }


    public List<FactureResponse> getAll() {

        return factureRepository
                .findAllByOrderByDateEmissionDesc()
                .stream()
                .map(factureMapper::toResponse)
                .toList();
    }



    public FactureResponse getById(Long id) {

        Facture facture = factureRepository
                .trouverFactureAvecLignes(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Facture introuvable avec l'id : " + id
                        )
                );

        return factureMapper.toResponse(facture);
    }


    public FactureResponse getByNumero(String numero) {

        if (numero == null || numero.isBlank()) {

            throw new BusinessException(
                    "Le numéro de facture est obligatoire."
            );
        }

        Facture facture = factureRepository
                .findByNumero(numero.trim())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Facture introuvable avec le numéro : "
                                        + numero
                        )
                );

        return factureMapper.toResponse(facture);
    }


    public FactureResponse getBySejour(Long sejourId) {

        Facture facture = factureRepository
                .findBySejour_Id(sejourId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Aucune facture trouvée "
                                        + "pour ce séjour."
                        )
                );

        return factureMapper.toResponse(facture);
    }


    public List<FactureResponse> getByClient(Long clientId) {

        if (!clientRepository.existsById(clientId)) {

            throw new ResourceNotFoundException(
                    "Client introuvable avec l'id : " + clientId
            );
        }

        return factureRepository
                .findBySejour_Reservation_Client_Id(clientId)
                .stream()
                .map(factureMapper::toResponse)
                .toList();
    }

    public List<FactureResponse> getByStatut(
            StatutFacture statut) {

        return factureRepository.findByStatut(statut)
                .stream()
                .map(factureMapper::toResponse)
                .toList();
    }

    public List<FactureResponse> getFacturesPayees() {

        return factureRepository
                .findByStatut(StatutFacture.PAYEE)
                .stream()
                .map(factureMapper::toResponse)
                .toList();
    }

    public List<FactureResponse> getFacturesNonPayees() {

        return factureRepository
                .findByStatut(StatutFacture.NON_PAYEE)
                .stream()
                .map(factureMapper::toResponse)
                .toList();
    }

    public List<FactureResponse> getByPeriode(
            LocalDate debut,
            LocalDate fin) {

        verifierPeriode(debut, fin);

        LocalDateTime dateDebut = debut.atStartOfDay();

        LocalDateTime dateFin =
                fin.plusDays(1).atStartOfDay();

        return factureRepository
                .trouverFacturesParPeriode(dateDebut, dateFin)
                .stream()
                .map(factureMapper::toResponse)
                .toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasAnyRole('RECEPTIONNISTE', 'COMPTABLE')")
    public FactureResponse payerFacture(Long id) {

        Facture facture = factureRepository
                .findByIdForUpdate(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Facture introuvable avec l'id : " + id
                        )
                );

        if (facture.getStatut() == StatutFacture.PAYEE
                || facture.getDatePaiement() != null) {

            throw new BusinessException(
                    "Cette facture est déjà payée."
            );
        }

        if (!calculsCoherents(facture)) {

            throw new BusinessException(
                    "Les calculs de cette facture sont incohérents."
            );
        }

        facture.setStatut(StatutFacture.PAYEE);

        facture.setDatePaiement(LocalDateTime.now());

        Facture updatedFacture =
                factureRepository.save(facture);

        return factureMapper.toResponse(updatedFacture);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'COMPTABLE')")
    public boolean verifierFacture(Long id) {

        Facture facture = factureRepository
                .trouverFactureAvecLignes(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Facture introuvable avec l'id : " + id
                        )
                );

        return calculsCoherents(facture);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'COMPTABLE')")
    public BigDecimal calculerChiffreAffaires(
            LocalDate debut,
            LocalDate fin) {

        verifierPeriode(debut, fin);

        LocalDateTime dateDebut = debut.atStartOfDay();

        LocalDateTime dateFin =
                fin.plusDays(1).atStartOfDay();

        return factureRepository.calculerChiffreAffaires(
                dateDebut,
                dateFin
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'COMPTABLE')")
    public BigDecimal calculerMontantEncaisse(
            LocalDate debut,
            LocalDate fin) {

        verifierPeriode(debut, fin);

        LocalDateTime dateDebut = debut.atStartOfDay();

        LocalDateTime dateFin =
                fin.plusDays(1).atStartOfDay();

        return factureRepository.calculerMontantEncaisse(
                StatutFacture.PAYEE,
                dateDebut,
                dateFin
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'COMPTABLE')")
    public BigDecimal calculerMontantImpaye() {

        return factureRepository.calculerMontantParStatut(
                StatutFacture.NON_PAYEE
        );
    }

    private String genererNumeroFacture() {

        return "FAC-"
                + LocalDate.now().getYear()
                + "-"
                + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .toUpperCase();
    }

    private void verifierPeriode(
            LocalDate debut,
            LocalDate fin) {

        if (debut == null || fin == null) {

            throw new BusinessException(
                    "Les dates de début et de fin sont obligatoires."
            );
        }

        if (fin.isBefore(debut)) {

            throw new BusinessException(
                    "La date de fin ne peut pas être "
                            + "antérieure à la date de début."
            );
        }
    }

    private boolean calculsCoherents(Facture facture) {

        if (facture.getLignes() == null
                || facture.getLignes().isEmpty()) {

            return false;
        }

        for (LigneFacture ligne : facture.getLignes()) {

            if (ligne.getQuantite() == null
                    || ligne.getQuantite() <= 0
                    || ligne.getPrixUnitaire() == null
                    || ligne.getSousTotal() == null
                    || ligne.getPrixUnitaire()
                    .compareTo(BigDecimal.ZERO) < 0) {

                return false;
            }

            BigDecimal sousTotalCalcule =
                    ligne.getPrixUnitaire().multiply(
                            BigDecimal.valueOf(
                                    ligne.getQuantite()
                            )
                    );

            if (sousTotalCalcule.compareTo(
                    ligne.getSousTotal()) != 0) {

                return false;
            }
        }
        BigDecimal montantRecalcule =
                ligneFactureRepository
                        .recalculerMontantFacture(facture.getId());
        return facture.getMontantTotal() != null
                && facture.getMontantTotal()
                .compareTo(BigDecimal.ZERO) > 0
                && montantRecalcule.compareTo(
                facture.getMontantTotal()
        ) == 0;
    }
}