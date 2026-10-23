package tn.esprit.autoloc.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.EquipementRepository;

import java.util.List;

@Service
@AllArgsConstructor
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
    public Equipement addEquipement(Equipement equipement) {
        return equipementRepository.save(equipement);
    }

    @Override
    public void removeEquipement(Long equipementId) {
        if (!equipementRepository.existsById(equipementId)) {
            throw new ResourceNotFoundException("Equipement introuvable : " + equipementId);
        }
        equipementRepository.deleteById(equipementId);
    }

    @Override
    public Equipement modifyEquipement(Equipement equipement) {
        if (equipement.getIdEquipement() == null || !equipementRepository.existsById(equipement.getIdEquipement())) {
            throw new ResourceNotFoundException("Equipement introuvable : " + equipement.getIdEquipement());
        }
        return equipementRepository.save(equipement);
    }
}
