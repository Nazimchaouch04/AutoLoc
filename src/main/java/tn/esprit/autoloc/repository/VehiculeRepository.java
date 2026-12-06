package tn.esprit.autoloc.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.time.LocalDate;
import java.util.List;

public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {

    Page<Vehicule> findByStatut(StatutVehicule statut, Pageable pageable);

    List<Vehicule> findByAgenceIdAgence(Long agenceId);

    @Query("""
            SELECT v FROM Vehicule v
            LEFT JOIN v.agence a
            WHERE v.statut <> tn.esprit.autoloc.domain.StatutVehicule.MAINTENANCE
              AND (:ville IS NULL OR LOWER(a.ville) = LOWER(:ville))
              AND (:categorie IS NULL OR v.categorie = :categorie)
              AND NOT EXISTS (
                  SELECT r FROM Reservation r
                  WHERE r.vehicule = v
                    AND r.statut IN (
                        tn.esprit.autoloc.domain.StatutReservation.EN_ATTENTE,
                        tn.esprit.autoloc.domain.StatutReservation.CONFIRMEE
                    )
                    AND r.dateDebut <= :dateFin
                    AND r.dateFin >= :dateDebut
              )
            """)
    Page<Vehicule> rechercherVehiculesDisponibles(@Param("ville") String ville,
                                                @Param("categorie") CategorieVehicule categorie,
                                                @Param("dateDebut") LocalDate dateDebut,
                                                @Param("dateFin") LocalDate dateFin,
                                                Pageable pageable);
}
