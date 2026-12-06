package tn.esprit.autoloc.web.dto;

import java.math.BigDecimal;

public record AgenceStatistiqueDTO(
        Long agenceId,
        String nomAgence,
        String ville,
        long totalVehicules,
        long vehiculesDisponibles,
        long vehiculesLoues,
        long vehiculesEnMaintenance,
        double tauxOccupationPourcent,
        BigDecimal chiffreAffaires
) {
}
