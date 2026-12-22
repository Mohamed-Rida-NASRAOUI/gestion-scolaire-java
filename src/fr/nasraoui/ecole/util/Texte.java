package fr.nasraoui.ecole.util;

import java.text.Normalizer;
import java.util.Locale;

/** Outils de comparaison de texte insensibles à la casse et aux accents. */
public final class Texte {
    private Texte() {
    }

    /** "  Élève  Été " -> "eleve ete". */
    public static String normaliser(String s) {
        if (s == null) {
            return "";
        }
        String sansAccents = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sansAccents.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }
}
