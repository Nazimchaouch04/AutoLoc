package tn.esprit.autoloc.web.dto;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.*;

import java.util.List;

@Component
public class AutoLocMapper {

    public Agence toEntity(AgenceRequestDTO dto) {
        Agence agence = new Agence();
        agence.setNom(dto.nom());
        agence.setVille(dto.ville());
        agence.setAdresse(dto.adresse());
        agence.setTelephone(dto.telephone());
        return agence;
    }

    public AgenceResponseDTO toDto(Agence agence) {
        return new AgenceResponseDTO(
                agence.getIdAgence(),
                agence.getNom(),
                agence.getVille(),
                agence.getAdresse(),
                agence.getTelephone(),
                agence.getVehicules() != null ? agence.getVehicules().size() : 0,
                agence.getEmployes() != null ? agence.getEmployes().size() : 0
        );
    }

    public Employe toEntity(EmployeRequestDTO dto) {
        Employe employe = new Employe();
        employe.setNom(dto.nom());
        employe.setPrenom(dto.prenom());
        employe.setRole(dto.role());
        return employe;
    }

    public EmployeResponseDTO toDto(Employe employe) {
        return new EmployeResponseDTO(
                employe.getIdEmploye(),
                employe.getNom(),
                employe.getPrenom(),
                employe.getRole(),
                employe.getAgence() != null ? employe.getAgence().getIdAgence() : null,
                employe.getAgence() != null ? employe.getAgence().getNom() : null
        );
    }

    public Equipement toEntity(EquipementRequestDTO dto) {
        Equipement equipement = new Equipement();
        equipement.setLibelle(dto.libelle());
        return equipement;
    }

    public EquipementResponseDTO toDto(Equipement equipement) {
        return new EquipementResponseDTO(
                equipement.getIdEquipement(),
                equipement.getLibelle()
        );
    }

    public Client toEntity(ClientRequestDTO dto) {
        Client client = new Client();
        client.setNom(dto.nom());
        client.setPrenom(dto.prenom());
        client.setEmail(dto.email());
        client.setTelephone(dto.telephone());
        client.setNumPermis(dto.numPermis());
        client.setDateInscription(dto.dateInscription());
        return client;
    }

    public ClientResponseDTO toDto(Client client) {
        return new ClientResponseDTO(
                client.getIdClient(),
                client.getNom(),
                client.getPrenom(),
                client.getEmail(),
                client.getTelephone(),
                client.getNumPermis(),
                client.getDateInscription()
        );
    }

    public Maintenance toEntity(MaintenanceRequestDTO dto) {
        Maintenance maintenance = new Maintenance();
        maintenance.setDateDebut(dto.dateDebut());
        maintenance.setDateFin(dto.dateFin());
        maintenance.setDescription(dto.description());
        return maintenance;
    }

    public MaintenanceResponseDTO toDto(Maintenance maintenance) {
        return new MaintenanceResponseDTO(
                maintenance.getIdMaintenance(),
                maintenance.getDateDebut(),
                maintenance.getDateFin(),
                maintenance.getDescription(),
                maintenance.getVehicule() != null ? maintenance.getVehicule().getIdVehicule() : null,
                maintenance.getVehicule() != null ? maintenance.getVehicule().getImmatriculation() : null
        );
    }

    public Reservation toEntity(ReservationRequestDTO dto) {
        Reservation reservation = new Reservation();
        reservation.setDateDebut(dto.dateDebut());
        reservation.setDateFin(dto.dateFin());
        return reservation;
    }

    public ReservationResponseDTO toDto(Reservation reservation) {
        String clientNomComplet = reservation.getClient() != null
                ? reservation.getClient().getPrenom() + " " + reservation.getClient().getNom()
                : null;
        return new ReservationResponseDTO(
                reservation.getIdReservation(),
                reservation.getDateDebut(),
                reservation.getDateFin(),
                reservation.getStatut(),
                reservation.getClient() != null ? reservation.getClient().getIdClient() : null,
                clientNomComplet,
                reservation.getVehicule() != null ? reservation.getVehicule().getIdVehicule() : null,
                reservation.getVehicule() != null ? reservation.getVehicule().getImmatriculation() : null,
                reservation.getContrat() != null ? reservation.getContrat().getIdContrat() : null
        );
    }

    public Paiement toEntity(PaiementRequestDTO dto) {
        Paiement paiement = new Paiement();
        paiement.setMontant(dto.montant());
        paiement.setDatePaiement(dto.datePaiement());
        paiement.setModePaiement(dto.modePaiement());
        return paiement;
    }

    public PaiementResponseDTO toDto(Paiement paiement) {
        return new PaiementResponseDTO(
                paiement.getIdPaiement(),
                paiement.getMontant(),
                paiement.getDatePaiement(),
                paiement.getModePaiement(),
                paiement.getContrat() != null ? paiement.getContrat().getIdContrat() : null
        );
    }

    public Contrat toEntity(ContratRequestDTO dto) {
        Contrat contrat = new Contrat();
        contrat.setDateSignature(dto.dateSignature());
        contrat.setMontantTotal(dto.montantTotal());
        contrat.setValide(dto.valide());
        return contrat;
    }

    public ContratResponseDTO toDto(Contrat contrat) {
        List<PaiementResponseDTO> paiementDtos = contrat.getPaiements() == null
                ? List.of()
                : contrat.getPaiements().stream()
                        .map(this::toDto)
                        .toList();

        return new ContratResponseDTO(
                contrat.getIdContrat(),
                contrat.getDateSignature(),
                contrat.getMontantTotal(),
                contrat.isValide(),
                contrat.getReservation() != null ? contrat.getReservation().getIdReservation() : null,
                paiementDtos
        );
    }
}
