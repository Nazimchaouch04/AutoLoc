package tn.esprit.autoloc.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.BusinessException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.MaintenanceRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class MaintenanceServiceImpl implements IMaintenanceService {

    private final MaintenanceRepository maintenanceRepository;
    private final VehiculeRepository vehiculeRepository;

    @Override
    public List<Maintenance> retrieveAllMaintenances() {
        return maintenanceRepository.findAll();
    }

    @Override
    public Maintenance retrieveMaintenance(Long maintenanceId) {
        return maintenanceRepository.findById(maintenanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance introuvable : " + maintenanceId));
    }

    @Override
    @Transactional
    public Maintenance addMaintenance(Maintenance maintenance) {
        return maintenanceRepository.save(maintenance);
    }

    @Override
    @Transactional
    public Maintenance planifierMaintenance(Long idVehicule, Maintenance maintenance) {
        if (maintenance.getDateFin() != null && maintenance.getDateFin().isBefore(maintenance.getDateDebut())) {
            throw new BusinessException("La date de fin de maintenance doit être postérieure à la date de début.");
        }
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule introuvable : " + idVehicule));

        if (vehicule.getStatut() == StatutVehicule.LOUE) {
            throw new BusinessException("Impossible de mettre en maintenance un véhicule actuellement loué.");
        }
        vehicule.addMaintenance(maintenance);
        if (!maintenance.getDateDebut().isAfter(LocalDate.now())) {
            vehicule.setStatut(StatutVehicule.MAINTENANCE);
        }
        return maintenanceRepository.save(maintenance);
    }

    @Override
    @Transactional
    public Maintenance cloturerMaintenance(Long idMaintenance) {
        Maintenance maintenance = retrieveMaintenance(idMaintenance);
        if (maintenance.getDateFin() == null) {
            maintenance.setDateFin(LocalDate.now());
        }
        Vehicule vehicule = maintenance.getVehicule();
        if (vehicule != null && vehicule.getStatut() == StatutVehicule.MAINTENANCE) {
            vehicule.setStatut(StatutVehicule.DISPONIBLE);
        }
        return maintenanceRepository.save(maintenance);
    }

    @Override
    @Transactional
    public void removeMaintenance(Long maintenanceId) {
        Maintenance maintenance = retrieveMaintenance(maintenanceId);
        if (maintenance.getVehicule() != null) {
            maintenance.getVehicule().removeMaintenance(maintenance);
        }
        maintenanceRepository.delete(maintenance);
    }

    @Override
    @Transactional
    public Maintenance modifyMaintenance(Maintenance maintenance) {
        Maintenance existante = retrieveMaintenance(maintenance.getIdMaintenance());
        if (maintenance.getDateFin() != null && maintenance.getDateFin().isBefore(maintenance.getDateDebut())) {
            throw new BusinessException("La date de fin de maintenance doit être postérieure à la date de début.");
        }
        existante.setDateDebut(maintenance.getDateDebut());
        existante.setDateFin(maintenance.getDateFin());
        existante.setDescription(maintenance.getDescription());
        return maintenanceRepository.save(existante);
    }
}
