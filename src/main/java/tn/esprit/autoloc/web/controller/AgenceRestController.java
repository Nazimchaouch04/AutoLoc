package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.web.dto.AgenceRequestDTO;
import tn.esprit.autoloc.web.dto.AgenceResponseDTO;
import tn.esprit.autoloc.web.dto.AutoLocMapper;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/agence")
@Tag(name = "Agences", description = "Gestion des agences de location")
public class AgenceRestController {

    private final IAgenceService agenceService;
    private final AutoLocMapper mapper;

    @GetMapping("/retrieve-all-agences")
    @Operation(summary = "Lister toutes les agences")
    public List<AgenceResponseDTO> getAgences() {
        return agenceService.retrieveAllAgences().stream()
                .map(mapper::toDto)
                .toList();
    }

    @GetMapping("/retrieve-agence/{agence-id}")
    @Operation(summary = "Consulter une agence par son identifiant")
    public AgenceResponseDTO retrieveAgence(@PathVariable("agence-id") Long agenceId) {
        return mapper.toDto(agenceService.retrieveAgence(agenceId));
    }

    @PostMapping("/add-agence")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer une nouvelle agence")
    public AgenceResponseDTO addAgence(@Valid @RequestBody AgenceRequestDTO dto) {
        return mapper.toDto(agenceService.addAgence(mapper.toEntity(dto)));
    }

    @DeleteMapping("/remove-agence/{agence-id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une agence")
    public void removeAgence(@PathVariable("agence-id") Long agenceId) {
        agenceService.removeAgence(agenceId);
    }

    @PutMapping("/modify-agence/{agence-id}")
    @Operation(summary = "Modifier une agence existante")
    public AgenceResponseDTO modifyAgence(@PathVariable("agence-id") Long agenceId,
                                          @Valid @RequestBody AgenceRequestDTO dto) {
        Agence agence = mapper.toEntity(dto);
        agence.setIdAgence(agenceId);
        return mapper.toDto(agenceService.modifyAgence(agence));
    }
}
