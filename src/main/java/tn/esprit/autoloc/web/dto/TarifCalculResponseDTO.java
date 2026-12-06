package tn.esprit.autoloc.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TarifCalculResponseDTO(
        Long vehiculeId,
        LocalDate dateDebut,
        LocalDate dateFin,
        String strategieAppliquee,
        BigDecimal montantTotal
) {
}
