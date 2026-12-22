package fr.nasraoui.ecole.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;

/** Règles d'affichage et d'arrondi centralisées (2 décimales, arrondi "au plus proche", virgule française). */
public final class Formatage {
    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final String NON_CALCULABLE = "Non calculable";

    private Formatage() {
    }

    /** Arrondi à 2 décimales (HALF_UP). Utilisé aussi pour déterminer l'appréciation. */
    public static double arrondir(double valeur) {
        return BigDecimal.valueOf(valeur).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public static String nombre(double valeur) {
        return String.format(Locale.FRANCE, "%.2f", arrondir(valeur));
    }

    /** Affiche "12,35" ou le texte fourni quand la moyenne n'existe pas (jamais "0"). */
    public static String moyenne(Optional<Double> moyenne, String texteSiAbsente) {
        return moyenne.map(Formatage::nombre).orElse(texteSiAbsente);
    }

    public static String moyenne(Optional<Double> moyenne) {
        return moyenne(moyenne, NON_CALCULABLE);
    }

    public static String date(LocalDate date) {
        return date.format(DATE);
    }
}
