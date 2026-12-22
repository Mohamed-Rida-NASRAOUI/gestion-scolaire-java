package fr.nasraoui.ecole.util;

import fr.nasraoui.ecole.exception.DonneeInvalideException;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.regex.Pattern;

/** Toutes les validations/conversions de données sont ici pour éviter de les dupliquer. */
public final class Validation {
    private static final Pattern NOM = Pattern.compile("\\p{L}[\\p{L} '’\\-]*");
    private static final Pattern IDENTIFIANT = Pattern.compile("[A-Za-z0-9_\\-]+");
    private static final DateTimeFormatter DATE_SAISIE =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Validation() {
    }

    // ---------- contrôles ----------

    public static String texteObligatoire(String valeur, String champ, int longueurMax) {
        if (valeur == null || valeur.trim().isEmpty()) {
            throw new DonneeInvalideException(champ + " obligatoire : la valeur ne peut pas être vide.");
        }
        String propre = valeur.trim().replaceAll("\\s+", " ");
        if (propre.length() > longueurMax) {
            throw new DonneeInvalideException(champ + " trop long (" + longueurMax + " caractères maximum).");
        }
        return propre;
    }

    public static String nomPropre(String valeur, String champ) {
        String propre = texteObligatoire(valeur, champ, 50);
        if (!NOM.matcher(propre).matches()) {
            throw new DonneeInvalideException(champ + " invalide : lettres, espaces, apostrophes et tirets uniquement.");
        }
        return propre;
    }

    public static String identifiant(String valeur) {
        String propre = texteObligatoire(valeur, "Identifiant", 20);
        if (!IDENTIFIANT.matcher(propre).matches()) {
            throw new DonneeInvalideException("Identifiant invalide : lettres, chiffres, '-' et '_' uniquement.");
        }
        return propre.toUpperCase(Locale.ROOT);
    }

    public static double noteSur20(double valeur) {
        if (Double.isNaN(valeur) || valeur < 0 || valeur > 20) {
            throw new DonneeInvalideException("Note invalide : elle doit être comprise entre 0 et 20.");
        }
        return valeur;
    }

    public static double coefficientStrictementPositif(double valeur, String champ) {
        if (Double.isNaN(valeur) || valeur <= 0) {
            throw new DonneeInvalideException(champ + " invalide : il doit être strictement positif.");
        }
        return valeur;
    }

    public static LocalDate dateNaissance(LocalDate date) {
        if (date == null) {
            throw new DonneeInvalideException("Date de naissance obligatoire.");
        }
        LocalDate aujourdhui = LocalDate.now();
        if (!date.isBefore(aujourdhui)) {
            throw new DonneeInvalideException("Date de naissance invalide : elle doit être dans le passé.");
        }
        int age = Period.between(date, aujourdhui).getYears();
        if (age < 5 || age > 30) {
            throw new DonneeInvalideException("Date de naissance invalide : l'âge d'un élève doit être compris entre 5 et 30 ans.");
        }
        return date;
    }

    public static LocalDate datePasseeOuAujourdhui(LocalDate date, String champ) {
        if (date == null) {
            throw new DonneeInvalideException(champ + " obligatoire.");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new DonneeInvalideException(champ + " invalide : elle ne peut pas être dans le futur.");
        }
        return date;
    }

    // ---------- conversions de saisie ----------

    public static int entier(String saisie) {
        try {
            return Integer.parseInt(saisie.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new DonneeInvalideException("Nombre entier attendu.");
        }
    }

    /** Accepte la virgule ou le point comme séparateur décimal. */
    public static double decimal(String saisie) {
        try {
            return Double.parseDouble(saisie.trim().replace(',', '.'));
        } catch (NumberFormatException | NullPointerException e) {
            throw new DonneeInvalideException("Nombre attendu (exemple : 14,5).");
        }
    }

    public static LocalDate date(String saisie) {
        try {
            return LocalDate.parse(saisie.trim(), DATE_SAISIE);
        } catch (Exception e) {
            throw new DonneeInvalideException("Date invalide : utilisez le format JJ/MM/AAAA (exemple : 15/05/2010).");
        }
    }
}
