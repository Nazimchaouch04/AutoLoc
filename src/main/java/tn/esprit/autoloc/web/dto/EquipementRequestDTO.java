package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EquipementRequestDTO(
        @NotBlank(message = "Le libellé de l'équipement est obligatoire")
        @Size(max = 100)
        String libelle
) {
}
