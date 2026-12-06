package tn.esprit.autoloc.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.time.LocalDate;
import java.util.List;

public interface IVehiculeService {

    List<Vehicule> retrieveAllVehicules();

    Page<Vehicule> retrieveVehiculesParStatut(StatutVehicule statut, Pageable pageable);

    Page<Vehicule> rechercherVehiculesDisponibles(String ville,
                                                CategorieVehicule categorie,
                                                LocalDate dateDebut,
                                                LocalDate dateFin,
                                                Pageable pageable);

    Vehicule retrieveVehicule(Long vehiculeId);

    Vehicule addVehicule(Vehicule vehicule);

    void removeVehicule(Long vehiculeId);

    Vehicule modifyVehicule(Vehicule vehicule);

    Vehicule affecterVehiculeAgence(Long idVehicule, Long idAgence);

    Vehicule desaffecterVehiculeAgence(Long idVehicule);

    Vehicule affecterEquipementVehicule(Long idVehicule, Long idEquipement);

    Vehicule desaffecterEquipementVehicule(Long idVehicule, Long idEquipement);
}
