package tn.esprit.autoloc.scheduler;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.repository.ContratRepository;
import tn.esprit.autoloc.repository.ReservationRepository;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@AllArgsConstructor
@ConditionalOnProperty(name = "autoloc.scheduler.enabled", havingValue = "true", matchIfMissing = true)
public class ContratEcheanceScheduler {

    private final ReservationRepository reservationRepository;
    private final ContratRepository contratRepository;

    /**
     * Libère automatiquement les véhicules dont la période de réservation confirmée est terminée.
     */
    @Transactional
    @Scheduled(cron = "0 0 1 * * *")
    public int libererVehiculesFinLocation() {
        LocalDate aujourdHui = LocalDate.now();
        List<Reservation> expirees = reservationRepository.findReservationsExpirees(aujourdHui);
        for (Reservation reservation : expirees) {
            reservation.setStatut(StatutReservation.TERMINEE);
            if (reservation.getVehicule() != null
                    && reservation.getVehicule().getStatut() == StatutVehicule.LOUE) {
                reservation.getVehicule().setStatut(StatutVehicule.DISPONIBLE);
            }
        }
        if (!expirees.isEmpty()) {
            reservationRepository.saveAll(expirees);
            log.info("[SCHEDULER] {} réservation(s) clôturée(s) et véhicule(s) libéré(s).", expirees.size());
        }
        return expirees.size();
    }

    /**
     * Signale les contrats valides arrivant à échéance dans les 48 heures.
     */
    @Transactional(readOnly = true)
    @Scheduled(cron = "0 0 8 * * *")
    public int alerterContratsProcheEcheance() {
        LocalDate aujourdHui = LocalDate.now();
        List<Contrat> proches = contratRepository.findContratsArrivantAEcheance(
                aujourdHui, aujourdHui.plusDays(2));
        for (Contrat contrat : proches) {
            log.info("[SCHEDULER-ALERTE] Contrat #{} (véhicule {}) arrive à échéance le {}.",
                    contrat.getIdContrat(),
                    contrat.getReservation().getVehicule().getImmatriculation(),
                    contrat.getReservation().getDateFin());
        }
        return proches.size();
    }
}
