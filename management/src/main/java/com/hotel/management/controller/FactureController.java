package com.hotel.management.controller;

import com.hotel.management.dto.response.FactureResponse;
import com.hotel.management.enums.StatutFacture;
import com.hotel.management.service.FactureService;

import lombok.RequiredArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/factures")
@RequiredArgsConstructor
public class FactureController {

    private final FactureService factureService;
    @GetMapping
    public ResponseEntity<List<FactureResponse>> getAll() {

        return ResponseEntity.ok(
                factureService.getAll()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactureResponse> getById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                factureService.getById(id)
        );
    }

    @GetMapping("/numero")
    public ResponseEntity<FactureResponse> getByNumero(
            @RequestParam String numero
    ) {

        return ResponseEntity.ok(
                factureService.getByNumero(numero)
        );
    }

    @GetMapping("/sejour/{sejourId}")
    public ResponseEntity<FactureResponse> getBySejour(
            @PathVariable Long sejourId
    ) {

        return ResponseEntity.ok(
                factureService.getBySejour(sejourId)
        );
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<FactureResponse>> getByClient(
            @PathVariable Long clientId
    ) {

        return ResponseEntity.ok(
                factureService.getByClient(clientId)
        );
    }

    @GetMapping("/statut/{statut}")
    public ResponseEntity<List<FactureResponse>> getByStatut(
            @PathVariable StatutFacture statut
    ) {

        return ResponseEntity.ok(
                factureService.getByStatut(statut)
        );
    }

    @GetMapping("/payees")
    public ResponseEntity<List<FactureResponse>>
    getFacturesPayees() {

        return ResponseEntity.ok(
                factureService.getFacturesPayees()
        );
    }

    @GetMapping("/non-payees")
    public ResponseEntity<List<FactureResponse>>
    getFacturesNonPayees() {

        return ResponseEntity.ok(
                factureService.getFacturesNonPayees()
        );
    }

    @GetMapping("/periode")
    public ResponseEntity<List<FactureResponse>> getByPeriode(

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate debut,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fin
    ) {

        return ResponseEntity.ok(
                factureService.getByPeriode(debut, fin)
        );
    }


    @PatchMapping("/{id}/payer")
    public ResponseEntity<FactureResponse> payerFacture(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                factureService.payerFacture(id)
        );
    }

    @GetMapping("/{id}/verifier")
    public ResponseEntity<Boolean> verifierFacture(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                factureService.verifierFacture(id)
        );
    }

    @GetMapping("/chiffre-affaires")
    public ResponseEntity<BigDecimal> calculerChiffreAffaires(

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate debut,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fin
    ) {

        return ResponseEntity.ok(
                factureService.calculerChiffreAffaires(
                        debut,
                        fin
                )
        );
    }

    @GetMapping("/montant-encaisse")
    public ResponseEntity<BigDecimal> calculerMontantEncaisse(

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate debut,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fin
    ) {

        return ResponseEntity.ok(
                factureService.calculerMontantEncaisse(
                        debut,
                        fin
                )
        );
    }

    @GetMapping("/montant-impaye")
    public ResponseEntity<BigDecimal> calculerMontantImpaye() {

        return ResponseEntity.ok(
                factureService.calculerMontantImpaye()
        );
    }
}