package tn.esprit.autoloc.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.BusinessException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.VehiculeRepository;
import tn.esprit.autoloc.service.tarification.TarificationStrategy;
import tn.esprit.autoloc.service.tarification.TarificationStrategyFactory;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class TarificationServiceImpl implements ITarificationService {

    private final VehiculeRepository vehiculeRepository;
    private final TarificationStrategyFactory strategyFactory;

    @Override
    public BigDecimal calculerMontantReservation(Long idVehicule, LocalDate dateDebut, LocalDate dateFin) {
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule introuvable : " + idVehicule));
        return calculerMontant(vehicule, dateDebut, dateFin);
    }

    @Override
    public BigDecimal calculerMontant(Vehicule vehicule, LocalDate dateDebut, LocalDate dateFin) {
        if (dateDebut == null || dateFin == null || dateFin.isBefore(dateDebut)) {
            throw new BusinessException("La période de tarification est invalide (dateFin >= dateDebut requise).");
        }
        TarificationStrategy strategy = strategyFactory.getStrategy(vehicule, dateDebut, dateFin);
        return strategy.calculerTarif(vehicule, dateDebut, dateFin);
    }

    @Override
    public String determinerStrategie(Long idVehicule, LocalDate dateDebut, LocalDate dateFin) {
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule introuvable : " + idVehicule));
        return strategyFactory.getStrategy(vehicule, dateDebut, dateFin).getNomStrategie();
    }
}
