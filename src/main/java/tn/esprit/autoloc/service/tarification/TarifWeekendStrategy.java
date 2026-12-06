package tn.esprit.autoloc.service.tarification;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;

@Component
public class TarifWeekendStrategy implements TarificationStrategy {

    @Override
    public String getNomStrategie() {
        return "WEEKEND";
    }

    @Override
    public boolean supports(Vehicule vehicule, LocalDate dateDebut, LocalDate dateFin) {
        long nbJours = TarificationSupport.calculerNombreJours(dateDebut, dateFin);
        if (nbJours > 3) {
            return false;
        }
        LocalDate current = dateDebut;
        while (!current.isAfter(dateFin)) {
            DayOfWeek day = current.getDayOfWeek();
            if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
                return true;
            }
            current = current.plusDays(1);
        }
        return false;
    }

    @Override
    public BigDecimal calculerTarif(Vehicule vehicule, LocalDate dateDebut, LocalDate dateFin) {
        long nbJours = TarificationSupport.calculerNombreJours(dateDebut, dateFin);
        BigDecimal base = TarificationSupport.calculerCoutBase(vehicule, nbJours);
        BigDecimal majoration = TarificationConfigSingleton.getInstance().getTauxMajorationWeekend();
        return base.multiply(majoration).setScale(2, RoundingMode.HALF_UP);
    }
}
