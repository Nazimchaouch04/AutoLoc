package tn.esprit.autoloc.service.tarification;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Vehicule;

import java.time.LocalDate;

/**
 * Pattern Factory : sélectionne la stratégie de tarification appropriée
 * selon la durée et la période demandées.
 */
@Component
@AllArgsConstructor
public class TarificationStrategyFactory {

    private final TarifLongueDureeStrategy longueDureeStrategy;
    private final TarifWeekendStrategy weekendStrategy;
    private final TarifStandardStrategy standardStrategy;

    public TarificationStrategy getStrategy(Vehicule vehicule, LocalDate dateDebut, LocalDate dateFin) {
        if (longueDureeStrategy.supports(vehicule, dateDebut, dateFin)) {
            return longueDureeStrategy;
        }
        if (weekendStrategy.supports(vehicule, dateDebut, dateFin)) {
            return weekendStrategy;
        }
        return standardStrategy;
    }
}
