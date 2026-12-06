package tn.esprit.autoloc.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.aspect.RequireRole;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.AgenceRepository;
import tn.esprit.autoloc.repository.EmployeRepository;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class EmployeServiceImpl implements IEmployeService {

    private final EmployeRepository employeRepository;
    private final AgenceRepository agenceRepository;

    @Override
    public List<Employe> retrieveAllEmployes() {
        return employeRepository.findAll();
    }

    @Override
    public Employe retrieveEmploye(Long employeId) {
        return employeRepository.findById(employeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employe introuvable : " + employeId));
    }

    @Override
    @Transactional
    public Employe addEmploye(Employe employe) {
        return employeRepository.save(employe);
    }

    @Override
    @Transactional
    public Employe addEmployePourAgence(Long idAgence, Employe employe) {
        Agence agence = agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException("Agence introuvable : " + idAgence));
        agence.addEmploye(employe);
        return employeRepository.save(employe);
    }

    @Override
    @Transactional
    public void removeEmploye(Long employeId) {
        Employe employe = retrieveEmploye(employeId);
        if (employe.getAgence() != null) {
            employe.getAgence().removeEmploye(employe);
        }
        employeRepository.delete(employe);
    }

    @Override
    @Transactional
    public Employe modifyEmploye(Employe employe) {
        Employe existant = retrieveEmploye(employe.getIdEmploye());
        existant.setNom(employe.getNom());
        existant.setPrenom(employe.getPrenom());
        existant.setRole(employe.getRole());
        return employeRepository.save(existant);
    }

    @Override
    @Transactional
    @RequireRole({"MANAGER", "ADMIN"})
    public Employe affecterAgenceEmploye(long idAgence, long idEmploye) {
        Employe employe = retrieveEmploye(idEmploye);
        Agence agence = agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException("Agence introuvable : " + idAgence));

        if (employe.getAgence() != null && !employe.getAgence().getIdAgence().equals(idAgence)) {
            employe.getAgence().getEmployes().remove(employe);
        }
        agence.addEmploye(employe);
        return employeRepository.save(employe);
    }

    @Override
    @Transactional
    public Employe transfererEmployeAgence(Long idEmploye, Long idNouvelleAgence) {
        return affecterAgenceEmploye(idNouvelleAgence, idEmploye);
    }
}
