package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ClientRequestDTO(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 50)
        String nom,

        @NotBlank(message = "Le prénom est obligatoire")
        @Size(max = 50)
        String prenom,

        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Format d'email invalide")
        @Size(max = 100)
        String email,

        @Size(max = 20)
        String telephone,

        @NotBlank(message = "Le numéro de permis est obligatoire")
        @Size(max = 30)
        String numPermis,

        LocalDate dateInscription
) {
}
