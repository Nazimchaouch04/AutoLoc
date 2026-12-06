package tn.esprit.autoloc.service.tarification;

import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Pattern Strategy : contrat commun pour les stratégies de calcul de tarif.
 */
public interface TarificationStrategy {

    String getNomStrategie();

    boolean supports(Vehicule vehicule, LocalDate dateDebut, LocalDate dateFin);

    BigDecimal calculerTarif(Vehicule vehicule, LocalDate dateDebut, LocalDate dateFin);
}
