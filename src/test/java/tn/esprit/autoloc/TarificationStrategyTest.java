package tn.esprit.autoloc;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.tarification.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class TarificationStrategyTest {

    private final TarificationStrategyFactory factory = new TarificationStrategyFactory(
            new TarifLongueDureeStrategy(),
            new TarifWeekendStrategy(),
            new TarifStandardStrategy()
    );

    @Test
    @DisplayName("Singleton : retourne toujours la même instance de configuration")
    void singletonRetourneMemeInstance() {
        TarificationConfigSingleton s1 = TarificationConfigSingleton.getInstance();
        TarificationConfigSingleton s2 = TarificationConfigSingleton.getInstance();
        assertThat(s1).isSameAs(s2);
    }

    @Test
    @DisplayName("Strategy STANDARD : jours ouvrés + équipements")
    void tarifStandardAvecEquipement() {
        Vehicule v = creerVehicule("100.00");
        Equipement gps = new Equipement();
        gps.setLibelle("GPS");
        v.addEquipement(gps);

        // Lundi à Mercredi (3 jours) -> 3 * (100 + 10) = 330.00
        LocalDate lundi = LocalDate.of(2026, 12, 7);
        LocalDate mercredi = LocalDate.of(2026, 12, 9);

        TarificationStrategy strategy = factory.getStrategy(v, lundi, mercredi);
        assertThat(strategy.getNomStrategie()).isEqualTo("STANDARD");
        assertThat(strategy.calculerTarif(v, lundi, mercredi)).isEqualByComparingTo("330.00");
    }

    @Test
    @DisplayName("Strategy WEEKEND : majoration de 15% sur un week-end <= 3 jours")
    void tarifWeekendMajoration() {
        Vehicule v = creerVehicule("100.00");
        // Samedi à Dimanche (2 jours) -> 2 * 100 * 1.15 = 230.00
        LocalDate samedi = LocalDate.of(2026, 12, 12);
        LocalDate dimanche = LocalDate.of(2026, 12, 13);

        TarificationStrategy strategy = factory.getStrategy(v, samedi, dimanche);
        assertThat(strategy.getNomStrategie()).isEqualTo("WEEKEND");
        assertThat(strategy.calculerTarif(v, samedi, dimanche)).isEqualByComparingTo("230.00");
    }

    @Test
    @DisplayName("Strategy LONGUE_DUREE : remise de 15% pour >= 7 jours")
    void tarifLongueDureeRemise() {
        Vehicule v = creerVehicule("100.00");
        // 10 jours -> 10 * 100 * 0.85 = 850.00
        LocalDate debut = LocalDate.of(2026, 12, 7);
        LocalDate fin = LocalDate.of(2026, 12, 16);

        TarificationStrategy strategy = factory.getStrategy(v, debut, fin);
        assertThat(strategy.getNomStrategie()).isEqualTo("LONGUE_DUREE");
        assertThat(strategy.calculerTarif(v, debut, fin)).isEqualByComparingTo("850.00");
    }

    private Vehicule creerVehicule(String tarif) {
        Vehicule v = new Vehicule();
        v.setImmatriculation("111 TUN 2222");
        v.setMarque("Renault");
        v.setModele("Clio");
        v.setCategorie(CategorieVehicule.CITADINE);
        v.setTarifJournalier(new BigDecimal(tarif));
        v.setStatut(StatutVehicule.DISPONIBLE);
        return v;
    }
}
