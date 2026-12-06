package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.AgenceStatistiqueDTO;
import tn.esprit.autoloc.web.dto.GlobalStatistiqueDTO;

import java.util.List;

public interface IStatistiqueService {

    List<AgenceStatistiqueDTO> getStatistiquesParAgence();

    GlobalStatistiqueDTO getStatistiquesGlobales();
}
