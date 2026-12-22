package fr.nasraoui.ecole.exception;

/** Exception de base de l'application : toutes les erreurs "métier" en héritent. */
public class GestionScolaireException extends RuntimeException {
    public GestionScolaireException(String message) {
        super(message);
    }
}
