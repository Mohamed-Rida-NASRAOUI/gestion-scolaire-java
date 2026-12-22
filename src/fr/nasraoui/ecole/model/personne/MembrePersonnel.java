package fr.nasraoui.ecole.model.personne;

import fr.nasraoui.ecole.util.Formatage;
import fr.nasraoui.ecole.util.Validation;

import java.time.LocalDate;
import java.time.Period;

/** Un membre du personnel : administratif, professeur, professeur principal ou proviseur. */
public abstract class MembrePersonnel extends Personne {
    private final LocalDate dateEmbauche;

    /** Date d'embauche = aujourd'hui. */
    protected MembrePersonnel(String id, String nom, String prenom) {
        this(id, nom, prenom, LocalDate.now());
    }

    protected MembrePersonnel(String id, String nom, String prenom, LocalDate dateEmbauche) {
        super(id, nom, prenom);
        this.dateEmbauche = Validation.datePasseeOuAujourdhui(dateEmbauche, "Date d'embauche");
    }

    public LocalDate getDateEmbauche() {
        return dateEmbauche;
    }

    public int getAncienneteEnAnnees() {
        return Period.between(dateEmbauche, LocalDate.now()).getYears();
    }

    /** Description de la fonction exercée, propre à chaque catégorie de personnel. */
    public abstract String getResponsabilites();

    @Override
    public String toString() {
        return super.toString() + " - " + getResponsabilites()
                + " (embauché(e) le " + Formatage.date(dateEmbauche) + ")";
    }
}
