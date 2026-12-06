package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.service.IEquipementService;
import tn.esprit.autoloc.web.dto.AutoLocMapper;
import tn.esprit.autoloc.web.dto.EquipementRequestDTO;
import tn.esprit.autoloc.web.dto.EquipementResponseDTO;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/equipement")
@Tag(name = "Équipements", description = "Gestion des équipements optionnels des véhicules")
public class EquipementRestController {

    private final IEquipementService equipementService;
    private final AutoLocMapper mapper;

    @GetMapping("/retrieve-all-equipements")
    @Operation(summary = "Lister tous les équipements")
    public List<EquipementResponseDTO> getEquipements() {
        return equipementService.retrieveAllEquipements().stream()
                .map(mapper::toDto)
                .toList();
    }

    @GetMapping("/retrieve-equipement/{equipement-id}")
    @Operation(summary = "Consulter un équipement")
    public EquipementResponseDTO retrieveEquipement(@PathVariable("equipement-id") Long equipementId) {
        return mapper.toDto(equipementService.retrieveEquipement(equipementId));
    }

    @PostMapping("/add-equipement")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un équipement")
    public EquipementResponseDTO addEquipement(@Valid @RequestBody EquipementRequestDTO dto) {
        return mapper.toDto(equipementService.addEquipement(mapper.toEntity(dto)));
    }

    @DeleteMapping("/remove-equipement/{equipement-id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un équipement")
    public void removeEquipement(@PathVariable("equipement-id") Long equipementId) {
        equipementService.removeEquipement(equipementId);
    }

    @PutMapping("/modify-equipement/{equipement-id}")
    @Operation(summary = "Modifier un équipement")
    public EquipementResponseDTO modifyEquipement(@PathVariable("equipement-id") Long equipementId,
                                                  @Valid @RequestBody EquipementRequestDTO dto) {
        Equipement equipement = mapper.toEntity(dto);
        equipement.setIdEquipement(equipementId);
        return mapper.toDto(equipementService.modifyEquipement(equipement));
    }
}
