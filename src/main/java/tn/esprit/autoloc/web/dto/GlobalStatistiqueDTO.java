package tn.esprit.autoloc.web.dto;

import java.math.BigDecimal;

public record GlobalStatistiqueDTO(
        long totalAgences,
        long totalVehicules,
        long totalClients,
        long totalReservations,
        BigDecimal chiffreAffairesGlobal
) {
}
