package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeMapper;
import tn.esprit.autoloc.web.dto.VehiculeRequestDTO;
import tn.esprit.autoloc.web.dto.VehiculeResponseDTO;

import java.time.LocalDate;
import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/vehicule")
@Tag(name = "Véhicules", description = "Gestion de la flotte, affectation aux agences et équipements")
public class VehiculeRestController {

    private final IVehiculeService vehiculeService;
    private final VehiculeMapper vehiculeMapper;

    @GetMapping("/retrieve-all-vehicules")
    @Operation(summary = "Lister tous les véhicules")
    public List<VehiculeResponseDTO> getVehicules() {
        return vehiculeService.retrieveAllVehicules().stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }

    @GetMapping("/par-statut")
    @Operation(summary = "Lister les véhicules par statut avec pagination")
    public Page<VehiculeResponseDTO> getVehiculesParStatut(
            @RequestParam StatutVehicule statut,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return vehiculeService.retrieveVehiculesParStatut(statut, PageRequest.of(page, size))
                .map(vehiculeMapper::toDto);
    }

    @GetMapping("/disponibles")
    @Operation(summary = "Rechercher les véhicules disponibles par ville, catégorie et période (paginé)")
    public Page<VehiculeResponseDTO> rechercherDisponibles(
            @RequestParam(required = false) String ville,
            @RequestParam(required = false) CategorieVehicule categorie,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return vehiculeService.rechercherVehiculesDisponibles(
                        ville, categorie, dateDebut, dateFin, PageRequest.of(page, size))
                .map(vehiculeMapper::toDto);
    }

    @GetMapping("/retrieve-vehicule/{vehicule-id}")
    @Operation(summary = "Consulter un véhicule par son identifiant")
    public VehiculeResponseDTO retrieveVehicule(@PathVariable("vehicule-id") Long vehiculeId) {
        return vehiculeMapper.toDto(vehiculeService.retrieveVehicule(vehiculeId));
    }

    @PostMapping("/add-vehicule")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ajouter un véhicule à la flotte")
    public VehiculeResponseDTO addVehicule(@Valid @RequestBody VehiculeRequestDTO dto) {
        return vehiculeMapper.toDto(vehiculeService.addVehicule(vehiculeMapper.toEntity(dto)));
    }

    @DeleteMapping("/remove-vehicule/{vehicule-id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un véhicule")
    public void removeVehicule(@PathVariable("vehicule-id") Long vehiculeId) {
        vehiculeService.removeVehicule(vehiculeId);
    }

    @PutMapping("/modify-vehicule/{vehicule-id}")
    @Operation(summary = "Modifier un véhicule")
    public VehiculeResponseDTO modifyVehicule(@PathVariable("vehicule-id") Long vehiculeId,
                                              @Valid @RequestBody VehiculeRequestDTO dto) {
        Vehicule vehicule = vehiculeMapper.toEntity(dto);
        vehicule.setIdVehicule(vehiculeId);
        return vehiculeMapper.toDto(vehiculeService.modifyVehicule(vehicule));
    }

    @PutMapping("/{idVehicule}/affecter-agence/{idAgence}")
    @Operation(summary = "Affecter un véhicule à une agence")
    public VehiculeResponseDTO affecterAgence(@PathVariable Long idVehicule,
                                              @PathVariable Long idAgence) {
        return vehiculeMapper.toDto(vehiculeService.affecterVehiculeAgence(idVehicule, idAgence));
    }

    @PutMapping("/{idVehicule}/desaffecter-agence")
    @Operation(summary = "Désaffecter un véhicule de son agence")
    public VehiculeResponseDTO desaffecterAgence(@PathVariable Long idVehicule) {
        return vehiculeMapper.toDto(vehiculeService.desaffecterVehiculeAgence(idVehicule));
    }

    @PutMapping("/{idVehicule}/affecter-equipement/{idEquipement}")
    @Operation(summary = "Associer un équipement à un véhicule")
    public VehiculeResponseDTO affecterEquipement(@PathVariable Long idVehicule,
                                                  @PathVariable Long idEquipement) {
        return vehiculeMapper.toDto(vehiculeService.affecterEquipementVehicule(idVehicule, idEquipement));
    }

    @DeleteMapping("/{idVehicule}/desaffecter-equipement/{idEquipement}")
    @Operation(summary = "Retirer un équipement d'un véhicule")
    public VehiculeResponseDTO desaffecterEquipement(@PathVariable Long idVehicule,
                                                     @PathVariable Long idEquipement) {
        return vehiculeMapper.toDto(vehiculeService.desaffecterEquipementVehicule(idVehicule, idEquipement));
    }
}
