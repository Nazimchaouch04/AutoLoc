package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AgenceRequestDTO(
        @NotBlank(message = "Le nom de l'agence est obligatoire")
        @Size(max = 100)
        String nom,

        @NotBlank(message = "La ville est obligatoire")
        @Size(max = 50)
        String ville,

        @NotBlank(message = "L'adresse est obligatoire")
        @Size(max = 150)
        String adresse,

        @Size(max = 20)
        String telephone
) {
}
