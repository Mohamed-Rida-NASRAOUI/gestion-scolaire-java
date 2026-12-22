package fr.nasraoui.ecole.model.scolaire;

/** Rôle d'un élève dans sa classe (sert à choisir la sous-classe à instancier). */
public enum TypeEleve {
    ORDINAIRE("Élève ordinaire"),
    DELEGUE("Délégué de classe"),
    SUPPLEANT("Délégué suppléant");

    private final String libelle;

    TypeEleve(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
