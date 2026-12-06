package tn.esprit.autoloc.service.event;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

import java.util.List;

/**
 * Sujet (Subject) du pattern Observer : notifie tous les ReservationObserver enregistrés.
 */
@Component
@AllArgsConstructor
public class ReservationEventPublisher {

    private final List<ReservationObserver> observers;

    public void notifyStatusChanged(Reservation reservation,
                                    StatutReservation ancienStatut,
                                    StatutReservation nouveauStatut) {
        for (ReservationObserver observer : observers) {
            observer.onReservationStatusChanged(reservation, ancienStatut, nouveauStatut);
        }
    }
}
