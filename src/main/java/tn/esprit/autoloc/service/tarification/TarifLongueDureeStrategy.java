package tn.esprit.autoloc.service.tarification;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Component
public class TarifLongueDureeStrategy implements TarificationStrategy {

    @Override
    public String getNomStrategie() {
        return "LONGUE_DUREE";
    }

    @Override
    public boolean supports(Vehicule vehicule, LocalDate dateDebut, LocalDate dateFin) {
        long nbJours = TarificationSupport.calculerNombreJours(dateDebut, dateFin);
        return nbJours >= TarificationConfigSingleton.getInstance().getSeuilLongueDureeJours();
    }

    @Override
    public BigDecimal calculerTarif(Vehicule vehicule, LocalDate dateDebut, LocalDate dateFin) {
        long nbJours = TarificationSupport.calculerNombreJours(dateDebut, dateFin);
        BigDecimal base = TarificationSupport.calculerCoutBase(vehicule, nbJours);
        BigDecimal remise = TarificationConfigSingleton.getInstance().getTauxRemiseLongueDuree();
        return base.multiply(remise).setScale(2, RoundingMode.HALF_UP);
    }
}
