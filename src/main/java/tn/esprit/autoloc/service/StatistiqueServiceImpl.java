package tn.esprit.autoloc.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.*;
import tn.esprit.autoloc.web.dto.AgenceStatistiqueDTO;
import tn.esprit.autoloc.web.dto.GlobalStatistiqueDTO;

import java.math.BigDecimal;
import java.util.List;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class StatistiqueServiceImpl implements IStatistiqueService {

    private final AgenceRepository agenceRepository;
    private final VehiculeRepository vehiculeRepository;
    private final ClientRepository clientRepository;
    private final ReservationRepository reservationRepository;
    private final ContratRepository contratRepository;

    @Override
    public List<AgenceStatistiqueDTO> getStatistiquesParAgence() {
        return agenceRepository.findAll().stream()
                .map(this::buildAgenceStatistique)
                .toList();
    }

    @Override
    public GlobalStatistiqueDTO getStatistiquesGlobales() {
        BigDecimal caGlobal = contratRepository.calculerChiffreAffairesGlobal();
        return new GlobalStatistiqueDTO(
                agenceRepository.count(),
                vehiculeRepository.count(),
                clientRepository.count(),
                reservationRepository.count(),
                caGlobal
        );
    }

    private AgenceStatistiqueDTO buildAgenceStatistique(Agence agence) {
        List<Vehicule> vehicules = vehiculeRepository.findByAgenceIdAgence(agence.getIdAgence());
        long total = vehicules.size();
        long disponibles = vehicules.stream().filter(v -> v.getStatut() == StatutVehicule.DISPONIBLE).count();
        long loues = vehicules.stream().filter(v -> v.getStatut() == StatutVehicule.LOUE).count();
        long maintenance = vehicules.stream().filter(v -> v.getStatut() == StatutVehicule.MAINTENANCE).count();

        double tauxOccupation = total == 0 ? 0.0 : Math.round((loues * 10000.0) / total) / 100.0;
        BigDecimal ca = contratRepository.calculerChiffreAffairesParAgence(agence.getIdAgence());

        return new AgenceStatistiqueDTO(
                agence.getIdAgence(),
                agence.getNom(),
                agence.getVille(),
                total,
                disponibles,
                loues,
                maintenance,
                tauxOccupation,
                ca
        );
    }
}
