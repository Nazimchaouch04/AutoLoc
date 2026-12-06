package tn.esprit.autoloc.service.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

@Slf4j
@Component
public class AuditReservationObserver implements ReservationObserver {

    @Override
    public void onReservationStatusChanged(Reservation reservation,
                                           StatutReservation ancienStatut,
                                           StatutReservation nouveauStatut) {
        log.info("[OBSERVER-AUDIT] Réservation #{} : {} -> {} (véhicule={}, client={})",
                reservation.getIdReservation(),
                ancienStatut,
                nouveauStatut,
                reservation.getVehicule() != null ? reservation.getVehicule().getImmatriculation() : "N/A",
                reservation.getClient() != null ? reservation.getClient().getEmail() : "N/A");
    }
}
