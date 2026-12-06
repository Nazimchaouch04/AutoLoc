package tn.esprit.autoloc.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.aspect.RequireRole;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.exception.BusinessException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.ContratRepository;
import tn.esprit.autoloc.repository.ReservationRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class ContratServiceImpl implements IContratService {

    private final ContratRepository contratRepository;
    private final ReservationRepository reservationRepository;
    private final ITarificationService tarificationService;

    @Override
    public List<Contrat> retrieveAllContrats() {
        return contratRepository.findAll();
    }

    @Override
    public Contrat retrieveContrat(Long contratId) {
        return contratRepository.findById(contratId)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat introuvable : " + contratId));
    }

    @Override
    @Transactional
    public Contrat addContrat(Contrat contrat) {
        return contratRepository.save(contrat);
    }

    @Override
    @Transactional
    public Contrat genererContrat(Long idReservation, BigDecimal montantTotal) {
        Reservation reservation = reservationRepository.findById(idReservation)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation introuvable : " + idReservation));

        if (reservation.getStatut() != StatutReservation.CONFIRMEE) {
            throw new BusinessException("Un contrat ne peut être généré que pour une réservation CONFIRMEE.");
        }
        if (reservation.getContrat() != null) {
            throw new BusinessException("Un contrat existe déjà pour la réservation " + idReservation);
        }

        Contrat contrat = new Contrat();
        contrat.setDateSignature(LocalDate.now());
        contrat.setMontantTotal(montantTotal);
        contrat.setValide(true);
        contrat.setReservation(reservation);
        reservation.setContrat(contrat);
        return contratRepository.save(contrat);
    }

    @Override
    @Transactional
    public Contrat genererContratDepuisReservation(Long idReservation) {
        Reservation reservation = reservationRepository.findById(idReservation)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation introuvable : " + idReservation));
        BigDecimal montantCalcule = tarificationService.calculerMontant(
                reservation.getVehicule(), reservation.getDateDebut(), reservation.getDateFin());
        return genererContrat(idReservation, montantCalcule);
    }

    @Override
    @Transactional
    public Contrat ajouterPaiement(Long idContrat, Paiement paiement) {
        Contrat contrat = retrieveContrat(idContrat);
        if (!contrat.isValide()) {
            throw new BusinessException("Impossible d'enregistrer un paiement sur un contrat résilié/invalide.");
        }
        if (paiement.getDatePaiement() == null) {
            paiement.setDatePaiement(LocalDate.now());
        }
        contrat.addPaiement(paiement);
        return contratRepository.save(contrat);
    }

    @Override
    @Transactional
    public Contrat retirerPaiement(Long idContrat, Long idPaiement) {
        Contrat contrat = retrieveContrat(idContrat);
        Paiement paiement = contrat.getPaiements().stream()
                .filter(p -> idPaiement.equals(p.getIdPaiement()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Paiement " + idPaiement + " introuvable pour le contrat " + idContrat));
        contrat.removePaiement(paiement);
        return contratRepository.save(contrat);
    }

    @Override
    @Transactional
    @RequireRole({"MANAGER", "ADMIN"})
    public Contrat resilierContrat(Long idContrat) {
        Contrat contrat = retrieveContrat(idContrat);
        contrat.setValide(false);
        return contratRepository.save(contrat);
    }

    @Override
    @Transactional
    public void removeContrat(Long contratId) {
        Contrat contrat = retrieveContrat(contratId);
        if (contrat.getReservation() != null) {
            contrat.getReservation().setContrat(null);
        }
        contratRepository.delete(contrat);
    }

    @Override
    @Transactional
    public Contrat modifyContrat(Contrat contrat) {
        Contrat existant = retrieveContrat(contrat.getIdContrat());
        existant.setDateSignature(contrat.getDateSignature());
        existant.setMontantTotal(contrat.getMontantTotal());
        existant.setValide(contrat.isValide());
        return contratRepository.save(existant);
    }
}
