package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.service.IStatistiqueService;
import tn.esprit.autoloc.web.dto.AgenceStatistiqueDTO;
import tn.esprit.autoloc.web.dto.GlobalStatistiqueDTO;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/statistiques")
@Tag(name = "Statistiques", description = "Indicateurs d'occupation et de chiffre d'affaires par agence")
public class StatistiqueController {

    private final IStatistiqueService statistiqueService;

    @GetMapping("/agences")
    @Operation(summary = "Statistiques d'occupation et de chiffre d'affaires par agence")
    public List<AgenceStatistiqueDTO> getStatistiquesAgences() {
        return statistiqueService.getStatistiquesParAgence();
    }

    @GetMapping("/global")
    @Operation(summary = "Statistiques globales de la plateforme")
    public GlobalStatistiqueDTO getStatistiquesGlobales() {
        return statistiqueService.getStatistiquesGlobales();
    }
}
