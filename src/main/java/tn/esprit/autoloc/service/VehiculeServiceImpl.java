package tn.esprit.autoloc.service;

import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.exception.BusinessException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.AgenceRepository;
import tn.esprit.autoloc.repository.EquipementRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class VehiculeServiceImpl implements IVehiculeService {

    private final VehiculeRepository vehiculeRepository;
    private final AgenceRepository agenceRepository;
    private final EquipementRepository equipementRepository;

    @Override
    public List<Vehicule> retrieveAllVehicules() {
        return vehiculeRepository.findAll();
    }

    @Override
    public Page<Vehicule> retrieveVehiculesParStatut(StatutVehicule statut, Pageable pageable) {
        return vehiculeRepository.findByStatut(statut, pageable);
    }

    @Override
    public Page<Vehicule> rechercherVehiculesDisponibles(String ville,
                                                       CategorieVehicule categorie,
                                                       LocalDate dateDebut,
                                                       LocalDate dateFin,
                                                       Pageable pageable) {
        if (dateDebut == null || dateFin == null || dateFin.isBefore(dateDebut)) {
            throw new BusinessException("La période de recherche est invalide (dateFin >= dateDebut requise).");
        }
        return vehiculeRepository.rechercherVehiculesDisponibles(ville, categorie, dateDebut, dateFin, pageable);
    }

    @Override
    public Vehicule retrieveVehicule(Long vehiculeId) {
        return vehiculeRepository.findById(vehiculeId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule introuvable : " + vehiculeId));
    }

    @Override
    @Transactional
    public Vehicule addVehicule(Vehicule vehicule) {
        return vehiculeRepository.save(vehicule);
    }

    @Override
    @Transactional
    public void removeVehicule(Long vehiculeId) {
        Vehicule vehicule = retrieveVehicule(vehiculeId);
        if (vehicule.getAgence() != null) {
            vehicule.getAgence().removeVehicule(vehicule);
        }
        vehiculeRepository.delete(vehicule);
    }

    @Override
    @Transactional
    public Vehicule modifyVehicule(Vehicule vehicule) {
        Vehicule existant = retrieveVehicule(vehicule.getIdVehicule());
        existant.setImmatriculation(vehicule.getImmatriculation());
        existant.setMarque(vehicule.getMarque());
        existant.setModele(vehicule.getModele());
        existant.setCategorie(vehicule.getCategorie());
        existant.setTarifJournalier(vehicule.getTarifJournalier());
        existant.setStatut(vehicule.getStatut());
        return vehiculeRepository.save(existant);
    }

    @Override
    @Transactional
    public Vehicule affecterVehiculeAgence(Long idVehicule, Long idAgence) {
        Vehicule vehicule = retrieveVehicule(idVehicule);
        Agence agence = agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException("Agence introuvable : " + idAgence));

        if (vehicule.getAgence() != null && !vehicule.getAgence().getIdAgence().equals(idAgence)) {
            vehicule.getAgence().removeVehicule(vehicule);
        }
        agence.addVehicule(vehicule);
        return vehiculeRepository.save(vehicule);
    }

    @Override
    @Transactional
    public Vehicule desaffecterVehiculeAgence(Long idVehicule) {
        Vehicule vehicule = retrieveVehicule(idVehicule);
        if (vehicule.getAgence() != null) {
            vehicule.getAgence().removeVehicule(vehicule);
        }
        return vehiculeRepository.save(vehicule);
    }

    @Override
    @Transactional
    public Vehicule affecterEquipementVehicule(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = retrieveVehicule(idVehicule);
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement introuvable : " + idEquipement));
        vehicule.addEquipement(equipement);
        return vehiculeRepository.save(vehicule);
    }

    @Override
    @Transactional
    public Vehicule desaffecterEquipementVehicule(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = retrieveVehicule(idVehicule);
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement introuvable : " + idEquipement));
        vehicule.removeEquipement(equipement);
        return vehiculeRepository.save(vehicule);
    }
}
