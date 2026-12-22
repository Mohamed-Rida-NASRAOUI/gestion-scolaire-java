package fr.nasraoui.ecole.exception;

/** L'utilisateur a tapé "annuler" pendant une saisie : on revient simplement au menu. */
public class OperationAnnuleeException extends RuntimeException {
    public OperationAnnuleeException() {
        super("Opération annulée");
    }
}
