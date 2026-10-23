package tn.esprit.autoloc.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.VehiculeRepository;

import java.math.BigDecimal;
import java.util.List;

@Configuration
@Profile("dev")
public class DataLoader {

    @Bean
    CommandLineRunner initVehicules(VehiculeRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }
            repository.saveAll(List.of(
                    creer("123 TUN 4567", "Renault", "Clio", CategorieVehicule.CITADINE, "80.00", StatutVehicule.DISPONIBLE),
                    creer("234 TUN 5678", "Peugeot", "508", CategorieVehicule.BERLINE, "150.00", StatutVehicule.DISPONIBLE),
                    creer("345 TUN 6789", "Toyota", "RAV4", CategorieVehicule.SUV, "220.00", StatutVehicule.LOUE)
            ));
        };
    }

    private Vehicule creer(String immat, String marque, String modele,
                           CategorieVehicule categorie, String tarif, StatutVehicule statut) {
        Vehicule v = new Vehicule();
        v.setImmatriculation(immat);
        v.setMarque(marque);
        v.setModele(modele);
        v.setCategorie(categorie);
        v.setTarifJournalier(new BigDecimal(tarif));
        v.setStatut(statut);
        return v;
    }
}