package tn.esprit.autoloc;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.exception.BusinessException;
import tn.esprit.autoloc.scheduler.ContratEcheanceScheduler;
import tn.esprit.autoloc.service.*;
import tn.esprit.autoloc.web.dto.AgenceStatistiqueDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class AutoLocWorkflowIntegrationTest {

    @Autowired private IAgenceService agenceService;
    @Autowired private IVehiculeService vehiculeService;
    @Autowired private IEquipementService equipementService;
    @Autowired private IClientService clientService;
    @Autowired private IReservationService reservationService;
    @Autowired private IContratService contratService;
    @Autowired private IStatistiqueService statistiqueService;
    @Autowired private ContratEcheanceScheduler scheduler;
    @Autowired private EntityManager em;

    @Test
    @DisplayName("Workflow complet : affectation, réservation, anti-chevauchement, contrat, paiement et stats")
    void workflowCompletLocation() {
        Agence agence = new Agence();
        agence.setNom("Agence Tunis Centre");
        agence.setVille("Tunis");
        agence.setAdresse("Avenue Habib Bourguiba");
        agence = agenceService.addAgence(agence);

        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation("500 TUN 9001");
        vehicule.setMarque("Peugeot");
        vehicule.setModele("208");
        vehicule.setCategorie(CategorieVehicule.CITADINE);
        vehicule.setTarifJournalier(new BigDecimal("100.00"));
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        vehicule = vehiculeService.addVehicule(vehicule);

        Equipement siegeBebe = new Equipement();
        siegeBebe.setLibelle("Siège bébé");
        siegeBebe = equipementService.addEquipement(siegeBebe);

        vehiculeService.affecterVehiculeAgence(vehicule.getIdVehicule(), agence.getIdAgence());
        vehiculeService.affecterEquipementVehicule(vehicule.getIdVehicule(), siegeBebe.getIdEquipement());

        Client client = new Client();
        client.setNom("Trabelsi");
        client.setPrenom("Amine");
        client.setEmail("amine.trabelsi@mail.tn");
        client.setNumPermis("PERMIS-9001");
        client = clientService.addClient(client);

        LocalDate debut = LocalDate.of(2026, 12, 14); // lundi
        LocalDate fin = LocalDate.of(2026, 12, 16);   // mercredi (3 jours)

        // Vérifier disponibilité avant réservation
        Page<Vehicule> disposAvant = vehiculeService.rechercherVehiculesDisponibles(
                "Tunis", CategorieVehicule.CITADINE, debut, fin, PageRequest.of(0, 10));
        Long vehiculeId = vehicule.getIdVehicule();
        assertThat(disposAvant.getContent()).anyMatch(v -> v.getIdVehicule().equals(vehiculeId));

        // Créer et confirmer la réservation
        Reservation r = new Reservation();
        r.setDateDebut(debut);
        r.setDateFin(fin);
        Reservation creee = reservationService.creerReservation(client.getIdClient(), vehiculeId, r);
        assertThat(creee.getStatut()).isEqualTo(StatutReservation.EN_ATTENTE);

        // Chevauchement refusé
        Reservation chevauchante = new Reservation();
        chevauchante.setDateDebut(debut.plusDays(1));
        chevauchante.setDateFin(fin.plusDays(1));
        Long clientId = client.getIdClient();
        assertThatThrownBy(() -> reservationService.creerReservation(clientId, vehiculeId, chevauchante))
                .isInstanceOf(BusinessException.class);

        // Véhicule n'est plus dans les disponibles sur cette période
        Page<Vehicule> disposApres = vehiculeService.rechercherVehiculesDisponibles(
                "Tunis", CategorieVehicule.CITADINE, debut, fin, PageRequest.of(0, 10));
        assertThat(disposApres.getContent()).noneMatch(v -> v.getIdVehicule().equals(vehiculeId));

        // Confirmation + Génération automatique de contrat (3 jours * (100 + 10) = 330.00)
        reservationService.confirmerReservation(creee.getIdReservation());
        Contrat contrat = contratService.genererContratDepuisReservation(creee.getIdReservation());
        assertThat(contrat.getMontantTotal()).isEqualByComparingTo("330.00");

        // Paiement
        Paiement paiement = new Paiement();
        paiement.setMontant(new BigDecimal("150.00"));
        paiement.setModePaiement(ModePaiement.CARTE);
        contratService.ajouterPaiement(contrat.getIdContrat(), paiement);
        em.flush();

        assertThat(contrat.getPaiements()).hasSize(1);

        // Statistiques par agence
        Long agenceId = agence.getIdAgence();
        List<AgenceStatistiqueDTO> stats = statistiqueService.getStatistiquesParAgence();
        assertThat(stats).anySatisfy(s -> {
            assertThat(s.agenceId()).isEqualTo(agenceId);
            assertThat(s.chiffreAffaires()).isEqualByComparingTo("330.00");
        });
    }

    @Test
    @DisplayName("Scheduler : libère automatiquement un véhicule dont la réservation confirmée est expirée")
    void schedulerLibereVehiculeExpire() {
        Vehicule v = new Vehicule();
        v.setImmatriculation("501 TUN 9002");
        v.setMarque("Kia");
        v.setModele("Picanto");
        v.setCategorie(CategorieVehicule.CITADINE);
        v.setTarifJournalier(new BigDecimal("75.00"));
        v.setStatut(StatutVehicule.DISPONIBLE);
        v = vehiculeService.addVehicule(v);

        Client c = new Client();
        c.setNom("Mansour");
        c.setPrenom("Lina");
        c.setEmail("lina.mansour@mail.tn");
        c.setNumPermis("PERMIS-9002");
        c = clientService.addClient(c);

        Reservation r = new Reservation();
        r.setDateDebut(LocalDate.now().minusDays(5));
        r.setDateFin(LocalDate.now().minusDays(1));
        Reservation creee = reservationService.creerReservation(c.getIdClient(), v.getIdVehicule(), r);
        reservationService.confirmerReservation(creee.getIdReservation());
        v.setStatut(StatutVehicule.LOUE);
        em.flush();

        int nbCloturees = scheduler.libererVehiculesFinLocation();
        em.flush();
        em.clear();

        assertThat(nbCloturees).isGreaterThanOrEqualTo(1);
        Reservation maj = reservationService.retrieveReservation(creee.getIdReservation());
        assertThat(maj.getStatut()).isEqualTo(StatutReservation.TERMINEE);
        assertThat(maj.getVehicule().getStatut()).isEqualTo(StatutVehicule.DISPONIBLE);
    }
}
