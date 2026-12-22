package fr.nasraoui.ecole.model.scolaire;

import fr.nasraoui.ecole.exception.DonneeInvalideException;
import fr.nasraoui.ecole.util.Texte;

import java.util.Arrays;
import java.util.stream.Collectors;

/** Niveaux autorisés (collège et lycée uniquement). Tout autre niveau est refusé. */
public enum Niveau {
    SIXIEME("6e", Cycle.COLLEGE, "6e", "6eme", "6", "sixieme"),
    CINQUIEME("5e", Cycle.COLLEGE, "5e", "5eme", "5", "cinquieme"),
    QUATRIEME("4e", Cycle.COLLEGE, "4e", "4eme", "4", "quatrieme"),
    TROISIEME("3e", Cycle.COLLEGE, "3e", "3eme", "3", "troisieme"),
    SECONDE("Seconde", Cycle.LYCEE, "2nde", "2de", "seconde"),
    PREMIERE("Première", Cycle.LYCEE, "1ere", "1re", "premiere"),
    TERMINALE("Terminale", Cycle.LYCEE, "terminale", "term", "tle");

    private final String libelle;
    private final Cycle cycle;
    private final String[] alias;

    Niveau(String libelle, Cycle cycle, String... alias) {
        this.libelle = libelle;
        this.cycle = cycle;
        this.alias = alias;
    }

    public String getLibelle() {
        return libelle;
    }

    public Cycle getCycle() {
        return cycle;
    }

    /** Convertit une saisie ("6eme", "Seconde", "tle"...) en niveau, ou refuse un niveau non autorisé. */
    public static Niveau depuisLibelle(String saisie) {
        String recherche = Texte.normaliser(saisie);
        for (Niveau niveau : values()) {
            if (Arrays.asList(niveau.alias).contains(recherche)) {
                return niveau;
            }
        }
        String acceptes = Arrays.stream(values()).map(Niveau::getLibelle).collect(Collectors.joining(", "));
        throw new DonneeInvalideException("Niveau non autorisé : \"" + saisie
                + "\". Niveaux acceptés (collège et lycée) : " + acceptes + ".");
    }

    @Override
    public String toString() {
        return libelle;
    }
}
