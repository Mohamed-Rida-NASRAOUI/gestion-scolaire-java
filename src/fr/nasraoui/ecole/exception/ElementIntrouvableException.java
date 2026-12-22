package fr.nasraoui.ecole.exception;

/** Un élément recherché (personne, classe, matière...) n'existe pas. */
public class ElementIntrouvableException extends GestionScolaireException {
    public ElementIntrouvableException(String message) {
        super(message);
    }
}
