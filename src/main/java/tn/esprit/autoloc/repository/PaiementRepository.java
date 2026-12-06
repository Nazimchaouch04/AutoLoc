package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Paiement;

import java.math.BigDecimal;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    @Query("SELECT COALESCE(SUM(p.montant), 0) FROM Paiement p WHERE p.contrat.idContrat = :contratId")
    BigDecimal sumMontantByContratId(@Param("contratId") Long contratId);
}
