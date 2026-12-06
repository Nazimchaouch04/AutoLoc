package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.service.IPaiementService;
import tn.esprit.autoloc.web.dto.AutoLocMapper;
import tn.esprit.autoloc.web.dto.PaiementRequestDTO;
import tn.esprit.autoloc.web.dto.PaiementResponseDTO;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/paiement")
@Tag(name = "Paiements", description = "Consultation et gestion des paiements")
public class PaiementRestController {

    private final IPaiementService paiementService;
    private final AutoLocMapper mapper;

    @GetMapping("/retrieve-all-paiements")
    @Operation(summary = "Lister tous les paiements")
    public List<PaiementResponseDTO> getPaiements() {
        return paiementService.retrieveAllPaiements().stream()
                .map(mapper::toDto)
                .toList();
    }

    @GetMapping("/retrieve-paiement/{paiement-id}")
    @Operation(summary = "Consulter un paiement par son identifiant")
    public PaiementResponseDTO retrievePaiement(@PathVariable("paiement-id") Long paiementId) {
        return mapper.toDto(paiementService.retrievePaiement(paiementId));
    }

    @DeleteMapping("/remove-paiement/{paiement-id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un paiement")
    public void removePaiement(@PathVariable("paiement-id") Long paiementId) {
        paiementService.removePaiement(paiementId);
    }

    @PutMapping("/modify-paiement/{paiement-id}")
    @Operation(summary = "Modifier un paiement")
    public PaiementResponseDTO modifyPaiement(@PathVariable("paiement-id") Long paiementId,
                                              @Valid @RequestBody PaiementRequestDTO dto) {
        Paiement paiement = mapper.toEntity(dto);
        paiement.setIdPaiement(paiementId);
        return mapper.toDto(paiementService.modifyPaiement(paiement));
    }
}
