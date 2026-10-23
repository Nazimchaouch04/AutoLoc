package tn.esprit.autoloc;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class AssociationsCascadeTest {

    @Autowired private VehiculeRepository vehiculeRepository;
    @Autowired private ClientRepository clientRepository;
    @Autowired private ReservationRepository reservationRepository;
    @Autowired private ContratRepository contratRepository;
    @Autowired private PaiementRepository paiementRepository;
    @Autowired private EquipementRepository equipementRepository;
    @Autowired private EntityManager em;

    @Test
    @DisplayName("PERSIST : enregistrer un contrat enregistre ses paiements")
    void persistContratEnregistreLesPaiements() {
        long avant = paiementRepository.count();

        Contrat contrat = creerContratAvecDeuxPaiements();
        em.flush();

        assertThat(paiementRepository.count()).isEqualTo(avant + 2);
        contrat.getPaiements().forEach(p -> assertThat(p.getIdPaiement()).isNotNull());
    }

    @Test
    @DisplayName("REMOVE : supprimer un contrat supprime ses paiements")
    void removeContratSupprimeLesPaiements() {
        long avant = paiementRepository.count();
        Contrat contrat = creerContratAvecDeuxPaiements();
        em.flush();
        Long idContrat = contrat.getIdContrat();

        contratRepository.delete(contrat);
        em.flush();

        assertThat(contratRepository.existsById(idContrat)).isFalse();
        assertThat(paiementRepository.count()).isEqualTo(avant);
    }

    @Test
    @DisplayName("orphanRemoval : retirer un paiement du contrat le supprime en base")
    void orphanRemovalSupprimeLePaiementRetire() {
        Contrat contrat = creerContratAvecDeuxPaiements();
        em.flush();
        Paiement paiement = contrat.getPaiements().iterator().next();
        Long idPaiement = paiement.getIdPaiement();

        contrat.removePaiement(paiement);
        em.flush();

        assertThat(paiementRepository.existsById(idPaiement)).isFalse();
        assertThat(contrat.getPaiements()).hasSize(1);
    }

    @Test
    @DisplayName("ManyToMany : PERSIST enregistre l'équipement, mais REMOVE ne le supprime pas")
    void equipementEstEnregistreMaisSurvitAuVehicule() {
        Equipement gps = new Equipement();
        gps.setLibelle("GPS");

        Vehicule vehicule = creerVehicule("999 TUN 0002");
        vehicule.getEquipements().add(gps);
        gps.getVehicules().add(vehicule);

        vehiculeRepository.save(vehicule);
        em.flush();
        assertThat(gps.getIdEquipement()).isNotNull();

        Long idGps = gps.getIdEquipement();
        vehiculeRepository.delete(vehicule);
        em.flush();

        assertThat(equipementRepository.existsById(idGps)).isTrue();
    }

    // ---------- méthodes utilitaires ----------

    private Vehicule creerVehicule(String immatriculation) {
        Vehicule v = new Vehicule();
        v.setImmatriculation(immatriculation);
        v.setMarque("Test");
        v.setModele("Modele");
        v.setCategorie(CategorieVehicule.CITADINE);
        v.setTarifJournalier(new BigDecimal("50.00"));
        v.setStatut(StatutVehicule.DISPONIBLE);
        return v;
    }

    private Reservation creerReservation() {
        Client client = new Client();
        client.setNom("Ben Ali");
        client.setPrenom("Sami");
        client.setEmail("sami.test@mail.tn");
        client.setNumPermis("PERMIS-TEST-001");
        client.setDateInscription(LocalDate.now());
        clientRepository.save(client);

        Vehicule vehicule = vehiculeRepository.save(creerVehicule("999 TUN 0001"));

        Reservation reservation = new Reservation();
        reservation.setDateDebut(LocalDate.now());
        reservation.setDateFin(LocalDate.now().plusDays(3));
        reservation.setStatut(StatutReservation.CONFIRMEE);
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        return reservationRepository.save(reservation);
    }

    private Paiement creerPaiement(String montant) {
        Paiement p = new Paiement();
        p.setMontant(new BigDecimal(montant));
        p.setDatePaiement(LocalDate.now());
        p.setModePaiement(ModePaiement.CARTE);
        return p;
    }

    private Contrat creerContratAvecDeuxPaiements() {
        Contrat contrat = new Contrat();
        contrat.setDateSignature(LocalDate.now());
        contrat.setMontantTotal(new BigDecimal("300.00"));
        contrat.setValide(true);
        contrat.setReservation(creerReservation());
        contrat.addPaiement(creerPaiement("100.00"));
        contrat.addPaiement(creerPaiement("200.00"));
        return contratRepository.save(contrat);
    }
}