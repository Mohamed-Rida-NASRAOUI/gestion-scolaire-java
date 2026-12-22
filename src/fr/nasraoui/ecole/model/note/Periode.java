package fr.nasraoui.ecole.model.note;

/** Périodes scolaires (trimestres). */
public enum Periode {
    TRIMESTRE_1("Trimestre 1"),
    TRIMESTRE_2("Trimestre 2"),
    TRIMESTRE_3("Trimestre 3");

    private final String libelle;

    Periode(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
