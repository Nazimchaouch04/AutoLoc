package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.exception.BusinessException;
import tn.esprit.autoloc.service.IEmployeService;
import tn.esprit.autoloc.web.dto.AutoLocMapper;
import tn.esprit.autoloc.web.dto.EmployeRequestDTO;
import tn.esprit.autoloc.web.dto.EmployeResponseDTO;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/employe")
@Tag(name = "Employés", description = "Gestion du personnel et affectation aux agences")
public class EmployeRestController {

    private final IEmployeService employeService;
    private final AutoLocMapper mapper;

    @GetMapping("/retrieve-all-employes")
    @Operation(summary = "Lister tous les employés")
    public List<EmployeResponseDTO> getEmployes() {
        return employeService.retrieveAllEmployes().stream()
                .map(mapper::toDto)
                .toList();
    }

    @GetMapping("/retrieve-employe/{employe-id}")
    @Operation(summary = "Consulter un employé par son identifiant")
    public EmployeResponseDTO retrieveEmploye(@PathVariable("employe-id") Long employeId) {
        return mapper.toDto(employeService.retrieveEmploye(employeId));
    }

    @PostMapping("/add-employe")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un employé rattaché à une agence")
    public EmployeResponseDTO addEmploye(@Valid @RequestBody EmployeRequestDTO dto) {
        if (dto.agenceId() == null) {
            throw new BusinessException("L'identifiant de l'agence (agenceId) est obligatoire pour créer un employé.");
        }
        Employe saved = employeService.addEmployePourAgence(dto.agenceId(), mapper.toEntity(dto));
        return mapper.toDto(saved);
    }

    @DeleteMapping("/remove-employe/{employe-id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un employé")
    public void removeEmploye(@PathVariable("employe-id") Long employeId) {
        employeService.removeEmploye(employeId);
    }

    @PutMapping("/modify-employe/{employe-id}")
    @Operation(summary = "Modifier un employé")
    public EmployeResponseDTO modifyEmploye(@PathVariable("employe-id") Long employeId,
                                            @Valid @RequestBody EmployeRequestDTO dto) {
        Employe employe = mapper.toEntity(dto);
        employe.setIdEmploye(employeId);
        return mapper.toDto(employeService.modifyEmploye(employe));
    }

    @PutMapping("/affecter-agence/{idAgence}/{idEmploye}")
    @Operation(summary = "Affecter ou transférer un employé vers une agence")
    public EmployeResponseDTO affecterAgenceEmploye(@PathVariable("idAgence") long idAgence,
                                                    @PathVariable("idEmploye") long idEmploye) {
        return mapper.toDto(employeService.affecterAgenceEmploye(idAgence, idEmploye));
    }
}
