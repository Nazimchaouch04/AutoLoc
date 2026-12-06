package tn.esprit.autoloc.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.aspect.RequireRole;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.BusinessException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.AgenceRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class AgenceServiceImpl implements IAgenceService {

    private final AgenceRepository agenceRepository;

    @Override
    public List<Agence> retrieveAllAgences() {
        return agenceRepository.findAll();
    }

    @Override
    public Agence retrieveAgence(Long agenceId) {
        return agenceRepository.findById(agenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Agence introuvable : " + agenceId));
    }

    @Override
    @Transactional
    public Agence addAgence(Agence agence) {
        return agenceRepository.save(agence);
    }

    @Override
    @Transactional
    @RequireRole({"ADMIN"})
    public void removeAgence(Long agenceId) {
        Agence agence = retrieveAgence(agenceId);
        if (!agence.getEmployes().isEmpty()) {
            throw new BusinessException(
                    "Impossible de supprimer l'agence " + agenceId + " : elle contient encore des employés.");
        }
        // Détacher les véhicules sans les supprimer (pas de cascade REMOVE sur Agence -> Vehicule)
        for (Vehicule vehicule : new ArrayList<>(agence.getVehicules())) {
            agence.removeVehicule(vehicule);
        }
        agenceRepository.delete(agence);
    }

    @Override
    @Transactional
    public Agence modifyAgence(Agence agence) {
        Agence existante = retrieveAgence(agence.getIdAgence());
        existante.setNom(agence.getNom());
        existante.setVille(agence.getVille());
        existante.setAdresse(agence.getAdresse());
        existante.setTelephone(agence.getTelephone());
        return agenceRepository.save(existante);
    }
}
