package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.service.IMaintenanceService;
import tn.esprit.autoloc.web.dto.AutoLocMapper;
import tn.esprit.autoloc.web.dto.MaintenanceRequestDTO;
import tn.esprit.autoloc.web.dto.MaintenanceResponseDTO;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/maintenance")
@Tag(name = "Maintenances", description = "Planification et clôture des maintenances véhicules")
public class MaintenanceRestController {

    private final IMaintenanceService maintenanceService;
    private final AutoLocMapper mapper;

    @GetMapping("/retrieve-all-maintenances")
    @Operation(summary = "Lister toutes les maintenances")
    public List<MaintenanceResponseDTO> getMaintenances() {
        return maintenanceService.retrieveAllMaintenances().stream()
                .map(mapper::toDto)
                .toList();
    }

    @GetMapping("/retrieve-maintenance/{maintenance-id}")
    @Operation(summary = "Consulter une maintenance")
    public MaintenanceResponseDTO retrieveMaintenance(@PathVariable("maintenance-id") Long maintenanceId) {
        return mapper.toDto(maintenanceService.retrieveMaintenance(maintenanceId));
    }

    @PostMapping("/planifier/{vehicule-id}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Planifier une maintenance pour un véhicule")
    public MaintenanceResponseDTO planifierMaintenance(@PathVariable("vehicule-id") Long vehiculeId,
                                                       @Valid @RequestBody MaintenanceRequestDTO dto) {
        return mapper.toDto(maintenanceService.planifierMaintenance(vehiculeId, mapper.toEntity(dto)));
    }

    @PutMapping("/cloturer/{maintenance-id}")
    @Operation(summary = "Clôturer une maintenance et rendre le véhicule disponible")
    public MaintenanceResponseDTO cloturerMaintenance(@PathVariable("maintenance-id") Long maintenanceId) {
        return mapper.toDto(maintenanceService.cloturerMaintenance(maintenanceId));
    }

    @DeleteMapping("/remove-maintenance/{maintenance-id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une maintenance")
    public void removeMaintenance(@PathVariable("maintenance-id") Long maintenanceId) {
        maintenanceService.removeMaintenance(maintenanceId);
    }

    @PutMapping("/modify-maintenance/{maintenance-id}")
    @Operation(summary = "Modifier une maintenance")
    public MaintenanceResponseDTO modifyMaintenance(@PathVariable("maintenance-id") Long maintenanceId,
                                                    @Valid @RequestBody MaintenanceRequestDTO dto) {
        Maintenance maintenance = mapper.toEntity(dto);
        maintenance.setIdMaintenance(maintenanceId);
        return mapper.toDto(maintenanceService.modifyMaintenance(maintenance));
    }
}
