package tn.esprit.autoloc.service.tarification;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class TarifStandardStrategy implements TarificationStrategy {

    @Override
    public String getNomStrategie() {
        return "STANDARD";
    }

    @Override
    public boolean supports(Vehicule vehicule, LocalDate dateDebut, LocalDate dateFin) {
        return true;
    }

    @Override
    public BigDecimal calculerTarif(Vehicule vehicule, LocalDate dateDebut, LocalDate dateFin) {
        long nbJours = TarificationSupport.calculerNombreJours(dateDebut, dateFin);
        return TarificationSupport.calculerCoutBase(vehicule, nbJours);
    }
}
