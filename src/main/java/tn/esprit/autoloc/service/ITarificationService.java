package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface ITarificationService {

    BigDecimal calculerMontantReservation(Long idVehicule, LocalDate dateDebut, LocalDate dateFin);

    BigDecimal calculerMontant(Vehicule vehicule, LocalDate dateDebut, LocalDate dateFin);

    String determinerStrategie(Long idVehicule, LocalDate dateDebut, LocalDate dateFin);
}
