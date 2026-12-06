package tn.esprit.autoloc.service.tarification;

import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;

/**
 * Méthodes utilitaires partagées pour le calcul du nombre de jours et des équipements.
 */
final class TarificationSupport {

    private TarificationSupport() {
    }

    static long calculerNombreJours(java.time.LocalDate dateDebut, java.time.LocalDate dateFin) {
        long jours = ChronoUnit.DAYS.between(dateDebut, dateFin) + 1;
        return Math.max(1L, jours);
    }

    static BigDecimal calculerCoutBase(Vehicule vehicule, long nbJours) {
        BigDecimal tarifEquipement = TarificationConfigSingleton.getInstance().getTarifEquipementParJour();
        int nbEquipements = vehicule.getEquipements() != null ? vehicule.getEquipements().size() : 0;
        BigDecimal coutJournalierTotal = vehicule.getTarifJournalier()
                .add(tarifEquipement.multiply(BigDecimal.valueOf(nbEquipements)));
        return coutJournalierTotal.multiply(BigDecimal.valueOf(nbJours)).setScale(2, RoundingMode.HALF_UP);
    }
}
