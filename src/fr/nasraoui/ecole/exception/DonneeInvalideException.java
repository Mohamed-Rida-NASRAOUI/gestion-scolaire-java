package fr.nasraoui.ecole.exception;

/** Une donnée saisie ou fournie est absente, mal formée ou hors des bornes autorisées. */
public class DonneeInvalideException extends GestionScolaireException {
    public DonneeInvalideException(String message) {
        super(message);
    }
}
