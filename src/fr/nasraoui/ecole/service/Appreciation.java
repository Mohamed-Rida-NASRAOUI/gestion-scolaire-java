package fr.nasraoui.ecole.service;

/** Appréciations générales et leurs seuils (moyenne générale arrondie à 2 décimales, sur 20). */
public enum Appreciation {
    EXCELLENT(18, "Excellent trimestre, félicitations."),
    TRES_BIEN(16, "Très bon trimestre."),
    BIEN(14, "Bon trimestre."),
    ASSEZ_BIEN(12, "Assez bon trimestre, continuez ainsi."),
    PASSABLE(10, "Résultats corrects mais fragiles."),
    FRAGILE(8, "Résultats insuffisants, des efforts sont nécessaires."),
    INSUFFISANT(0, "Résultats très insuffisants, un accompagnement est conseillé.");

    private final double seuilMinimum;
    private final String texte;

    Appreciation(double seuilMinimum, String texte) {
        this.seuilMinimum = seuilMinimum;
        this.texte = texte;
    }

    public double getSeuilMinimum() {
        return seuilMinimum;
    }

    public String getTexte() {
        return texte;
    }

    /** Les valeurs sont déclarées du seuil le plus haut au plus bas : la première qui convient gagne. */
    public static Appreciation pour(double moyenneArrondie) {
        for (Appreciation a : values()) {
            if (moyenneArrondie >= a.seuilMinimum) {
                return a;
            }
        }
        return INSUFFISANT;
    }
}
