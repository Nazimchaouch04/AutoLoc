package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.service.ITarificationService;
import tn.esprit.autoloc.web.dto.TarifCalculResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@AllArgsConstructor
@RequestMapping("/tarification")
@Tag(name = "Tarification", description = "Simulation et calcul de tarif selon les stratégies AutoLoc")
public class TarificationRestController {

    private final ITarificationService tarificationService;

    @GetMapping("/calculer")
    @Operation(summary = "Calculer le tarif d'une location pour un véhicule et une période")
    public TarifCalculResponseDTO calculerTarif(
            @RequestParam Long vehiculeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        BigDecimal montant = tarificationService.calculerMontantReservation(vehiculeId, dateDebut, dateFin);
        String strategie = tarificationService.determinerStrategie(vehiculeId, dateDebut, dateFin);
        return new TarifCalculResponseDTO(vehiculeId, dateDebut, dateFin, strategie, montant);
    }
}
