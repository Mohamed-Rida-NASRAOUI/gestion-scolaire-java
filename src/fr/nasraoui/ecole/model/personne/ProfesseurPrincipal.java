package fr.nasraoui.ecole.model.personne;

import fr.nasraoui.ecole.util.Validation;

import java.time.LocalDate;

/**
 * Un professeur principal EST un professeur qui assume une responsabilité supplémentaire :
 * le suivi d'une classe. L'héritage {@code ProfesseurPrincipal extends Professeur} reflète
 * exactement cette règle ; la matière enseignée n'est donc pas dupliquée.
 */
public class ProfesseurPrincipal extends Professeur {
    private final String classeResponsable;

    public ProfesseurPrincipal(String id, String nom, String prenom, String matiereEnseignee, String classeResponsable) {
        super(id, nom, prenom, matiereEnseignee);
        this.classeResponsable = Validation.texteObligatoire(classeResponsable, "Classe", 20);
    }

    public ProfesseurPrincipal(String id, String nom, String prenom, String matiereEnseignee,
                               String classeResponsable, LocalDate dateEmbauche) {
        super(id, nom, prenom, matiereEnseignee, dateEmbauche);
        this.classeResponsable = Validation.texteObligatoire(classeResponsable, "Classe", 20);
    }

    /** Code de la classe dont il est responsable (ex. "6A"). */
    public String getClasseResponsable() {
        return classeResponsable;
    }

    @Override
    public String getRole() {
        return "Professeur principal";
    }

    @Override
    public String getResponsabilites() {
        return super.getResponsabilites() + " ; professeur principal de la classe " + classeResponsable;
    }
}
