package tn.esprit.autoloc.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.EquipementRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class EquipementServiceImpl implements IEquipementService {

    private final EquipementRepository equipementRepository;

    @Override
    public List<Equipement> retrieveAllEquipements() {
        return equipementRepository.findAll();
    }

    @Override
    public Equipement retrieveEquipement(Long equipementId) {
        return equipementRepository.findById(equipementId)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement introuvable : " + equipementId));
    }

    @Override
    @Transactional
    public Equipement addEquipement(Equipement equipement) {
        return equipementRepository.save(equipement);
    }

    @Override
    @Transactional
    public void removeEquipement(Long equipementId) {
        Equipement equipement = retrieveEquipement(equipementId);
        for (Vehicule vehicule : new ArrayList<>(equipement.getVehicules())) {
            vehicule.removeEquipement(equipement);
        }
        equipementRepository.delete(equipement);
    }

    @Override
    @Transactional
    public Equipement modifyEquipement(Equipement equipement) {
        Equipement existant = retrieveEquipement(equipement.getIdEquipement());
        existant.setLibelle(equipement.getLibelle());
        return equipementRepository.save(existant);
    }
}
