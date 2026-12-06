package tn.esprit.autoloc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.service.IAgenceService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class AutoLocWebMvcTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private IAgenceService agenceService;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    @DisplayName("Validation DTO : rejette un véhicule invalide avec 400 Bad Request")
    void validationVehiculeInvalideRetourne400() throws Exception {
        String payloadInvalide = """
                {
                  "immatriculation": "",
                  "marque": "Renault",
                  "modele": "Clio",
                  "categorie": "CITADINE",
                  "tarifJournalier": -10,
                  "statut": "DISPONIBLE"
                }
                """;

        mockMvc.perform(post("/vehicule/add-vehicule")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadInvalide))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Erreur de validation"))
                .andExpect(jsonPath("$.fieldErrors.immatriculation").exists())
                .andExpect(jsonPath("$.fieldErrors.tarifJournalier").exists());
    }

    @Test
    @DisplayName("REST + DTO : création et lecture d'un véhicule")
    void creationEtLectureVehiculeDto() throws Exception {
        String payloadValide = """
                {
                  "immatriculation": "777 TUN 7777",
                  "marque": "Volkswagen",
                  "modele": "Golf",
                  "categorie": "BERLINE",
                  "tarifJournalier": 140.00,
                  "statut": "DISPONIBLE"
                }
                """;

        mockMvc.perform(post("/vehicule/add-vehicule")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadValide))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.immatriculation").value("777 TUN 7777"))
                .andExpect(jsonPath("$.categorie").value("BERLINE"));
    }

    @Test
    @DisplayName("Spring AOP @RequireRole : refuse CLIENT (403) et autorise ADMIN (204) sur suppression d'agence")
    void aopControleRoleSurSuppressionAgence() throws Exception {
        Agence agence = new Agence();
        agence.setNom("Agence Sousse");
        agence.setVille("Sousse");
        agence.setAdresse("Boulevard du 14 Janvier");
        agence = agenceService.addAgence(agence);

        mockMvc.perform(delete("/agence/remove-agence/" + agence.getIdAgence())
                        .header("X-User-Role", "CLIENT"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Accès refusé"));

        mockMvc.perform(delete("/agence/remove-agence/" + agence.getIdAgence())
                        .header("X-User-Role", "ADMIN"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Statistiques REST : retourne les indicateurs globaux")
    void statistiquesGlobalesRetourne200() throws Exception {
        mockMvc.perform(get("/statistiques/global"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalVehicules").isNumber())
                .andExpect(jsonPath("$.chiffreAffairesGlobal").exists());
    }
}
