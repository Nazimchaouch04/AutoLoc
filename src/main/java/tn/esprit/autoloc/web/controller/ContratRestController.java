package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.web.dto.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/contrat")
@Tag(name = "Contrats", description = "Génération de contrats et gestion des paiements associés")
public class ContratRestController {

    private final IContratService contratService;
    private final AutoLocMapper mapper;

    @GetMapping("/retrieve-all-contrats")
    @Operation(summary = "Lister tous les contrats")
    public List<ContratResponseDTO> getContrats() {
        return contratService.retrieveAllContrats().stream()
                .map(mapper::toDto)
                .toList();
    }

    @GetMapping("/retrieve-contrat/{contrat-id}")
    @Operation(summary = "Consulter un contrat par son identifiant")
    public ContratResponseDTO retrieveContrat(@PathVariable("contrat-id") Long contratId) {
        return mapper.toDto(contratService.retrieveContrat(contratId));
    }

    @PostMapping("/generer/{reservation-id}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Générer un contrat à partir d'une réservation confirmée (calcul automatique du tarif)")
    public ContratResponseDTO genererContrat(@PathVariable("reservation-id") Long reservationId) {
        return mapper.toDto(contratService.genererContratDepuisReservation(reservationId));
    }

    @PostMapping("/{contrat-id}/paiements")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ajouter un paiement à un contrat")
    public ContratResponseDTO ajouterPaiement(@PathVariable("contrat-id") Long contratId,
                                              @Valid @RequestBody PaiementRequestDTO dto) {
        return mapper.toDto(contratService.ajouterPaiement(contratId, mapper.toEntity(dto)));
    }

    @DeleteMapping("/{contrat-id}/paiements/{paiement-id}")
    @Operation(summary = "Retirer un paiement d'un contrat (suppression via orphanRemoval)")
    public ContratResponseDTO retirerPaiement(@PathVariable("contrat-id") Long contratId,
                                              @PathVariable("paiement-id") Long paiementId) {
        return mapper.toDto(contratService.retirerPaiement(contratId, paiementId));
    }

    @PutMapping("/{contrat-id}/resilier")
    @Operation(summary = "Résilier un contrat")
    public ContratResponseDTO resilierContrat(@PathVariable("contrat-id") Long contratId) {
        return mapper.toDto(contratService.resilierContrat(contratId));
    }

    @DeleteMapping("/remove-contrat/{contrat-id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un contrat (et ses paiements en cascade)")
    public void removeContrat(@PathVariable("contrat-id") Long contratId) {
        contratService.removeContrat(contratId);
    }

    @PutMapping("/modify-contrat/{contrat-id}")
    @Operation(summary = "Modifier un contrat")
    public ContratResponseDTO modifyContrat(@PathVariable("contrat-id") Long contratId,
                                            @Valid @RequestBody ContratRequestDTO dto) {
        Contrat contrat = mapper.toEntity(dto);
        contrat.setIdContrat(contratId);
        return mapper.toDto(contratService.modifyContrat(contrat));
    }
}
