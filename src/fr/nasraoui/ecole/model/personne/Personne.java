package fr.nasraoui.ecole.model.personne;

import fr.nasraoui.ecole.util.Validation;

import java.util.Locale;

/**
 * Classe de base de toutes les personnes de l'établissement.
 *
 * <p>Règle d'égalité : deux personnes sont égales si et seulement si elles ont le même identifiant.
 * L'identifiant est stable et unique, alors que le nom/prénom peuvent changer ou être partagés
 * (homonymes). Ainsi, un élève qui devient délégué reste la même personne.</p>
 */
public abstract class Personne {
    private final String id;
    private String nom;
    private String prenom;

    protected Personne(String id, String nom, String prenom) {
        this.id = Validation.identifiant(id);
        this.nom = Validation.nomPropre(nom, "Nom");
        this.prenom = Validation.nomPropre(prenom, "Prénom");
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setNom(String nom) {
        this.nom = Validation.nomPropre(nom, "Nom");
    }

    public void setPrenom(String prenom) {
        this.prenom = Validation.nomPropre(prenom, "Prénom");
    }

    /** "Emma MARTIN". */
    public String getNomComplet() {
        return prenom + " " + nom.toUpperCase(Locale.ROOT);
    }

    /** Libellé du rôle, propre à chaque sous-classe (polymorphisme). */
    public abstract String getRole();

    @Override
    public final boolean equals(Object autre) {
        if (this == autre) {
            return true;
        }
        if (!(autre instanceof Personne)) {
            return false;
        }
        return id.equals(((Personne) autre).id);
    }

    @Override
    public final int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return getRole() + " [" + id + "] " + getNomComplet();
    }
}
