package fr.nasraoui.ecole.model.personne;

import fr.nasraoui.ecole.util.Validation;

import java.time.LocalDate;

/** Chef d'établissement. Il n'enseigne pas : il hérite donc directement de {@link MembrePersonnel}. */
public class Proviseur extends MembrePersonnel {
    private final String bureau;

    public Proviseur(String id, String nom, String prenom) {
        super(id, nom, prenom);
        this.bureau = "Bureau de direction";
    }

    public Proviseur(String id, String nom, String prenom, String bureau, LocalDate dateEmbauche) {
        super(id, nom, prenom, dateEmbauche);
        this.bureau = Validation.texteObligatoire(bureau, "Bureau", 50);
    }

    public String getBureau() {
        return bureau;
    }

    /** Ligne de signature affichée en bas des bulletins. */
    public String getSignature() {
        return "Le proviseur : " + getNomComplet();
    }

    @Override
    public String getRole() {
        return "Proviseur";
    }

    @Override
    public String getResponsabilites() {
        return "Direction de l'établissement (" + bureau + ")";
    }
}
