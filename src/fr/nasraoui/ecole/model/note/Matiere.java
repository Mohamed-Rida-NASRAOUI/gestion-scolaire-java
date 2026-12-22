package fr.nasraoui.ecole.model.note;

import fr.nasraoui.ecole.util.Texte;
import fr.nasraoui.ecole.util.Validation;

/** Matière enseignée. Son coefficient sert à pondérer la moyenne générale. */
public class Matiere {
    private final String nom;
    private final double coefficient;

    public Matiere(String nom) {
        this(nom, 1.0);
    }

    public Matiere(String nom, double coefficient) {
        this.nom = Validation.texteObligatoire(nom, "Nom de la matière", 50);
        this.coefficient = Validation.coefficientStrictementPositif(coefficient, "Coefficient de la matière");
    }

    public String getNom() {
        return nom;
    }

    public double getCoefficient() {
        return coefficient;
    }

    /** Deux matières sont égales si elles ont le même nom (sans tenir compte de la casse ni des accents). */
    @Override
    public boolean equals(Object autre) {
        return this == autre
                || (autre instanceof Matiere && Texte.normaliser(nom).equals(Texte.normaliser(((Matiere) autre).nom)));
    }

    @Override
    public int hashCode() {
        return Texte.normaliser(nom).hashCode();
    }

    @Override
    public String toString() {
        return nom;
    }
}
