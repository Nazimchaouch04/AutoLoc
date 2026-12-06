package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;

import java.math.BigDecimal;
import java.util.List;

public interface IContratService {

    List<Contrat> retrieveAllContrats();

    Contrat retrieveContrat(Long contratId);

    Contrat addContrat(Contrat contrat);

    Contrat genererContrat(Long idReservation, BigDecimal montantTotal);

    Contrat genererContratDepuisReservation(Long idReservation);

    Contrat ajouterPaiement(Long idContrat, Paiement paiement);

    Contrat retirerPaiement(Long idContrat, Long idPaiement);

    Contrat resilierContrat(Long idContrat);

    void removeContrat(Long contratId);

    Contrat modifyContrat(Contrat contrat);
}
