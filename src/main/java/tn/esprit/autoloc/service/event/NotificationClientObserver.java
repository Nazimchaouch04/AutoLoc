package tn.esprit.autoloc.service.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

@Slf4j
@Component
public class NotificationClientObserver implements ReservationObserver {

    @Override
    public void onReservationStatusChanged(Reservation reservation,
                                           StatutReservation ancienStatut,
                                           StatutReservation nouveauStatut) {
        if (reservation.getClient() == null) {
            return;
        }
        if (nouveauStatut == StatutReservation.CONFIRMEE || nouveauStatut == StatutReservation.ANNULEE) {
            log.info("[OBSERVER-NOTIFICATION] Envoi d'e-mail à {} : votre réservation #{} est maintenant {}.",
                    reservation.getClient().getEmail(),
                    reservation.getIdReservation(),
                    nouveauStatut);
        }
    }
}
