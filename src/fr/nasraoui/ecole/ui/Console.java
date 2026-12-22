package fr.nasraoui.ecole.ui;

import fr.nasraoui.ecole.exception.FinDeSaisieException;
import fr.nasraoui.ecole.exception.GestionScolaireException;
import fr.nasraoui.ecole.exception.OperationAnnuleeException;
import fr.nasraoui.ecole.util.Validation;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.function.Function;

/**
 * Entrées/sorties console. Toute saisie incorrecte est signalée et redemandée : le programme ne plante pas.
 * Taper "annuler" pendant une saisie abandonne l'opération en cours.
 */
public class Console {
    private final BufferedReader entree;
    private final PrintStream sortie;

    public Console(InputStream in, PrintStream out) {
        this.entree = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        this.sortie = out;
    }

    public void println(String texte) {
        sortie.println(texte);
    }

    public void println() {
        sortie.println();
    }

    public void titre(String titre) {
        println();
        println("=== " + titre + " ===");
    }

    public void erreur(String message) {
        println("[Erreur] " + message);
    }

    public void succes(String message) {
        println("[OK] " + message);
    }

    /** Lit une ligne brute (peut être vide). Fin du flux = FinDeSaisieException. */
    public String lireLigne(String invite) {
        sortie.print(invite);
        sortie.flush();
        try {
            String ligne = entree.readLine();
            if (ligne == null) {
                throw new FinDeSaisieException();
            }
            return ligne.trim();
        } catch (IOException e) {
            throw new FinDeSaisieException();
        }
    }

    /** Redemande tant que le convertisseur lève une erreur métier ; "annuler" abandonne. */
    public <T> T lire(String invite, Function<String, T> convertisseur) {
        while (true) {
            String saisie = lireLigne(invite);
            if (saisie.equalsIgnoreCase("annuler")) {
                throw new OperationAnnuleeException();
            }
            try {
                return convertisseur.apply(saisie);
            } catch (GestionScolaireException e) {
                erreur(e.getMessage() + " Réessayez (ou tapez 'annuler').");
            }
        }
    }

    public int lireChoix(String invite, int min, int max) {
        while (true) {
            String saisie = lireLigne(invite);
            try {
                int valeur = Validation.entier(saisie);
                if (valeur >= min && valeur <= max) {
                    return valeur;
                }
            } catch (GestionScolaireException e) {
                // tombe dans le message ci-dessous
            }
            erreur("Choix invalide : entrez un nombre entre " + min + " et " + max + ".");
        }
    }

    public double lireDecimal(String invite) {
        return lire(invite, Validation::decimal);
    }

    public LocalDate lireDate(String invite) {
        return lire(invite, Validation::date);
    }

    public boolean confirmer(String question) {
        while (true) {
            String saisie = lireLigne(question + " (o/n) : ").toLowerCase();
            if (saisie.equals("o") || saisie.equals("oui")) {
                return true;
            }
            if (saisie.equals("n") || saisie.equals("non")) {
                return false;
            }
            erreur("Répondez par 'o' (oui) ou 'n' (non).");
        }
    }
}
