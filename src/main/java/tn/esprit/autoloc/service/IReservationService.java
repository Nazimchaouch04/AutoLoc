package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Reservation;

import java.util.List;

public interface IReservationService {

    List<Reservation> retrieveAllReservations();

    Reservation retrieveReservation(Long reservationId);

    Reservation addReservation(Reservation reservation);

    Reservation creerReservation(Long idClient, Long idVehicule, Reservation reservation);

    Reservation confirmerReservation(Long idReservation);

    Reservation annulerReservation(Long idReservation);

    Reservation terminerReservation(Long idReservation);

    void removeReservation(Long reservationId);

    Reservation modifyReservation(Reservation reservation);
}
