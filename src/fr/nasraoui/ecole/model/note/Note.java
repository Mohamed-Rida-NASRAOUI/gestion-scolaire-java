package fr.nasraoui.ecole.model.note;

import fr.nasraoui.ecole.exception.DonneeInvalideException;
import fr.nasraoui.ecole.model.scolaire.Eleve;
import fr.nasraoui.ecole.util.Formatage;
import fr.nasraoui.ecole.util.Validation;

import java.time.LocalDate;

/** Une note (sur 20) obtenue par un élève dans une matière. Objet immuable, validé à la construction. */
public class Note {
    private final Eleve eleve;
    private final Matiere matiere;
    private final Periode periode;
    private final String intitule;
    private final LocalDate date;
    private final double valeur;
    private final double coefficient;

    public Note(Eleve eleve, Matiere matiere, Periode periode, String intitule,
                LocalDate date, double valeur, double coefficient) {
        if (eleve == null || matiere == null || periode == null) {
            throw new DonneeInvalideException("Une note doit être associée à un élève, une matière et une période.");
        }
        this.eleve = eleve;
        this.matiere = matiere;
        this.periode = periode;
        this.intitule = Validation.texteObligatoire(intitule, "Intitulé de l'évaluation", 60);
        this.date = Validation.datePasseeOuAujourdhui(date, "Date de l'évaluation");
        this.valeur = Validation.noteSur20(valeur);
        this.coefficient = Validation.coefficientStrictementPositif(coefficient, "Coefficient de la note");
    }

    /** Surcharge : note du jour, coefficient 1. */
    public Note(Eleve eleve, Matiere matiere, Periode periode, String intitule, double valeur) {
        this(eleve, matiere, periode, intitule, LocalDate.now(), valeur, 1.0);
    }

    public Eleve getEleve() {
        return eleve;
    }

    public Matiere getMatiere() {
        return matiere;
    }

    public Periode getPeriode() {
        return periode;
    }

    public String getIntitule() {
        return intitule;
    }

    public LocalDate getDate() {
        return date;
    }

    public double getValeur() {
        return valeur;
    }

    public double getCoefficient() {
        return coefficient;
    }

    @Override
    public String toString() {
        return Formatage.date(date) + " - " + matiere + " - " + intitule + " : "
                + Formatage.nombre(valeur) + "/20 (coef. " + Formatage.nombre(coefficient) + ", " + periode + ")";
    }
}
