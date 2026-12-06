package tn.esprit.autoloc.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.exception.BusinessException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.ClientRepository;
import tn.esprit.autoloc.repository.ReservationRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;
import tn.esprit.autoloc.service.event.ReservationEventPublisher;

import java.time.LocalDate;
import java.util.List;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class ReservationServiceImpl implements IReservationService {

    private final ReservationRepository reservationRepository;
    private final ClientRepository clientRepository;
    private final VehiculeRepository vehiculeRepository;
    private final ReservationEventPublisher eventPublisher;

    @Override
    public List<Reservation> retrieveAllReservations() {
        return reservationRepository.findAll();
    }

    @Override
    public Reservation retrieveReservation(Long reservationId) {
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation introuvable : " + reservationId));
    }

    @Override
    @Transactional
    public Reservation addReservation(Reservation reservation) {
        return reservationRepository.save(reservation);
    }

    @Override
    @Transactional
    public Reservation creerReservation(Long idClient, Long idVehicule, Reservation reservation) {
        if (reservation.getDateDebut() == null || reservation.getDateFin() == null
                || reservation.getDateFin().isBefore(reservation.getDateDebut())) {
            throw new BusinessException("La période de réservation est invalide (dateFin >= dateDebut requise).");
        }

        Client client = clientRepository.findById(idClient)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable : " + idClient));
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule introuvable : " + idVehicule));

        if (vehicule.getStatut() == StatutVehicule.MAINTENANCE) {
            throw new BusinessException("Le véhicule " + vehicule.getImmatriculation() + " est en maintenance.");
        }
        if (reservationRepository.existsOverlappingReservation(
                idVehicule, reservation.getDateDebut(), reservation.getDateFin())) {
            throw new BusinessException("Le véhicule est déjà réservé sur la période demandée.");
        }

        reservation.setStatut(StatutReservation.EN_ATTENTE);
        client.addReservation(reservation);
        vehicule.getReservations().add(reservation);
        reservation.setVehicule(vehicule);
        Reservation saved = reservationRepository.save(reservation);
        eventPublisher.notifyStatusChanged(saved, null, StatutReservation.EN_ATTENTE);
        return saved;
    }

    @Override
    @Transactional
    public Reservation confirmerReservation(Long idReservation) {
        Reservation reservation = retrieveReservation(idReservation);
        if (reservation.getStatut() != StatutReservation.EN_ATTENTE) {
            throw new BusinessException("Seule une réservation EN_ATTENTE peut être confirmée.");
        }
        Vehicule vehicule = reservation.getVehicule();
        if (vehicule.getStatut() == StatutVehicule.MAINTENANCE) {
            throw new BusinessException("Impossible de confirmer : le véhicule est en maintenance.");
        }
        StatutReservation ancienStatut = reservation.getStatut();
        reservation.setStatut(StatutReservation.CONFIRMEE);
        if (!reservation.getDateDebut().isAfter(LocalDate.now())) {
            vehicule.setStatut(StatutVehicule.LOUE);
        }
        Reservation saved = reservationRepository.save(reservation);
        eventPublisher.notifyStatusChanged(saved, ancienStatut, StatutReservation.CONFIRMEE);
        return saved;
    }

    @Override
    @Transactional
    public Reservation annulerReservation(Long idReservation) {
        Reservation reservation = retrieveReservation(idReservation);
        if (reservation.getStatut() == StatutReservation.TERMINEE
                || reservation.getStatut() == StatutReservation.ANNULEE) {
            throw new BusinessException("Cette réservation ne peut plus être annulée.");
        }
        StatutReservation ancienStatut = reservation.getStatut();
        reservation.setStatut(StatutReservation.ANNULEE);
        Vehicule vehicule = reservation.getVehicule();
        if (vehicule != null && vehicule.getStatut() == StatutVehicule.LOUE) {
            vehicule.setStatut(StatutVehicule.DISPONIBLE);
        }
        Reservation saved = reservationRepository.save(reservation);
        eventPublisher.notifyStatusChanged(saved, ancienStatut, StatutReservation.ANNULEE);
        return saved;
    }

    @Override
    @Transactional
    public Reservation terminerReservation(Long idReservation) {
        Reservation reservation = retrieveReservation(idReservation);
        if (reservation.getStatut() != StatutReservation.CONFIRMEE) {
            throw new BusinessException("Seule une réservation CONFIRMEE peut être terminée.");
        }
        StatutReservation ancienStatut = reservation.getStatut();
        reservation.setStatut(StatutReservation.TERMINEE);
        Vehicule vehicule = reservation.getVehicule();
        if (vehicule != null && vehicule.getStatut() == StatutVehicule.LOUE) {
            vehicule.setStatut(StatutVehicule.DISPONIBLE);
        }
        Reservation saved = reservationRepository.save(reservation);
        eventPublisher.notifyStatusChanged(saved, ancienStatut, StatutReservation.TERMINEE);
        return saved;
    }

    @Override
    @Transactional
    public void removeReservation(Long reservationId) {
        Reservation reservation = retrieveReservation(reservationId);
        if (reservation.getContrat() != null) {
            throw new BusinessException("Impossible de supprimer une réservation liée à un contrat.");
        }
        if (reservation.getClient() != null) {
            reservation.getClient().removeReservation(reservation);
        }
        if (reservation.getVehicule() != null) {
            reservation.getVehicule().getReservations().remove(reservation);
        }
        reservationRepository.delete(reservation);
    }

    @Override
    @Transactional
    public Reservation modifyReservation(Reservation reservation) {
        Reservation existante = retrieveReservation(reservation.getIdReservation());
        if (reservation.getDateDebut() != null && reservation.getDateFin() != null
                && reservation.getDateFin().isBefore(reservation.getDateDebut())) {
            throw new BusinessException("La période de réservation est invalide.");
        }
        existante.setDateDebut(reservation.getDateDebut());
        existante.setDateFin(reservation.getDateFin());
        if (reservation.getStatut() != null) {
            existante.setStatut(reservation.getStatut());
        }
        return reservationRepository.save(existante);
    }
}
