package fr.nasraoui.ecole.exception;

/** Une règle de gestion est violée (doublon, double affectation, classe pleine...). */
public class RegleGestionException extends GestionScolaireException {
    public RegleGestionException(String message) {
        super(message);
    }
}
