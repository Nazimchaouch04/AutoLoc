package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ContratRepository extends JpaRepository<Contrat, Long> {

    @Query("""
            SELECT c FROM Contrat c
            JOIN FETCH c.reservation r
            JOIN FETCH r.vehicule v
            WHERE c.valide = true
              AND r.dateFin BETWEEN :debut AND :fin
            """)
    List<Contrat> findContratsArrivantAEcheance(@Param("debut") LocalDate debut,
                                                @Param("fin") LocalDate fin);

    @Query("""
            SELECT COALESCE(SUM(c.montantTotal), 0)
            FROM Contrat c
            WHERE c.valide = true
              AND c.reservation.vehicule.agence.idAgence = :agenceId
            """)
    BigDecimal calculerChiffreAffairesParAgence(@Param("agenceId") Long agenceId);

    @Query("SELECT COALESCE(SUM(c.montantTotal), 0) FROM Contrat c WHERE c.valide = true")
    BigDecimal calculerChiffreAffairesGlobal();
}
