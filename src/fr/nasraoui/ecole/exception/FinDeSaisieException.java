package fr.nasraoui.ecole.exception;

/** Le flux d'entrée est terminé (Ctrl+D, fin de fichier) : l'application se ferme proprement. */
public class FinDeSaisieException extends RuntimeException {
    public FinDeSaisieException() {
        super("Fin du flux d'entrée");
    }
}
