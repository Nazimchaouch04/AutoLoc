package tn.esprit.autoloc.service.event;

import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

/**
 * Pattern Observer : contrat des observateurs réagissant aux changements d'état d'une réservation.
 */
public interface ReservationObserver {

    void onReservationStatusChanged(Reservation reservation,
                                    StatutReservation ancienStatut,
                                    StatutReservation nouveauStatut);
}
