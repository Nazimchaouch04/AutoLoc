package tn.esprit.autoloc.web.dto;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;

import java.util.List;

@Component
public class VehiculeMapper {

    public Vehicule toEntity(VehiculeRequestDTO dto) {
        Vehicule v = new Vehicule();
        v.setImmatriculation(dto.immatriculation());
        v.setMarque(dto.marque());
        v.setModele(dto.modele());
        v.setCategorie(dto.categorie());
        v.setTarifJournalier(dto.tarifJournalier());
        v.setStatut(dto.statut());
        return v;
    }

    public VehiculeResponseDTO toDto(Vehicule v) {
        List<String> equipementLabels = v.getEquipements() == null
                ? List.of()
                : v.getEquipements().stream()
                        .map(Equipement::getLibelle)
                        .sorted()
                        .toList();

        return new VehiculeResponseDTO(
                v.getIdVehicule(),
                v.getImmatriculation(),
                v.getMarque(),
                v.getModele(),
                v.getCategorie(),
                v.getTarifJournalier(),
                v.getStatut(),
                v.getAgence() != null ? v.getAgence().getIdAgence() : null,
                v.getAgence() != null ? v.getAgence().getNom() : null,
                equipementLabels
        );
    }
}
