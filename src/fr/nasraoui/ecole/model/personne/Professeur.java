package fr.nasraoui.ecole.model.personne;

import fr.nasraoui.ecole.util.Validation;

import java.time.LocalDate;

/**
 * Professeur. La matière enseignée est conservée sous forme de texte pour que le package
 * {@code personne} ne dépende pas du package {@code note} (pas de dépendance circulaire).
 */
public class Professeur extends MembrePersonnel {
    private final String matiereEnseignee;

    public Professeur(String id, String nom, String prenom, String matiereEnseignee) {
        super(id, nom, prenom);
        this.matiereEnseignee = Validation.texteObligatoire(matiereEnseignee, "Matière enseignée", 50);
    }

    public Professeur(String id, String nom, String prenom, String matiereEnseignee, LocalDate dateEmbauche) {
        super(id, nom, prenom, dateEmbauche);
        this.matiereEnseignee = Validation.texteObligatoire(matiereEnseignee, "Matière enseignée", 50);
    }

    public String getMatiereEnseignee() {
        return matiereEnseignee;
    }

    @Override
    public String getRole() {
        return "Professeur";
    }

    @Override
    public String getResponsabilites() {
        return "Enseigne : " + matiereEnseignee;
    }
}
