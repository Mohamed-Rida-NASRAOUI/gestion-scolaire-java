package fr.nasraoui.ecole.model.scolaire;

/** Cycle d'enseignement : seuls le collège et le lycée sont gérés. */
public enum Cycle {
    COLLEGE("Collège"),
    LYCEE("Lycée");

    private final String libelle;

    Cycle(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
