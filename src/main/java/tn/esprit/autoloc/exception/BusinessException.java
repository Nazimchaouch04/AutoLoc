package tn.esprit.autoloc.exception;

/**
 * Exception métier levée lorsqu'une règle de gestion AutoLoc n'est pas respectée
 * (chevauchement de réservation, statut incompatible, transition invalide, etc.).
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
