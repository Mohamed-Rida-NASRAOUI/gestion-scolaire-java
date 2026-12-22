package fr.nasraoui.ecole.app;

import fr.nasraoui.ecole.exception.FinDeSaisieException;
import fr.nasraoui.ecole.model.Etablissement;
import fr.nasraoui.ecole.service.DonneesDemo;
import fr.nasraoui.ecole.ui.Console;
import fr.nasraoui.ecole.ui.ContexteApplication;
import fr.nasraoui.ecole.ui.MenuPrincipal;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * Point d'entrée. Option de lancement : {@code --demo} charge directement les données de démonstration
 * (sinon la question est posée au démarrage).
 */
public class Main {
    public static void main(String[] args) {
        PrintStream sortie = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        Console console = new Console(System.in, sortie);
        Etablissement etablissement = new Etablissement("Collège-Lycée des Quinconces");
        ContexteApplication ctx = new ContexteApplication(etablissement, console);

        console.println("Gestion d'un établissement scolaire - " + etablissement.getNom());
        try {
            boolean demo = Arrays.asList(args).contains("--demo")
                    || console.confirmer("Charger les données de démonstration ?");
            if (demo) {
                DonneesDemo.charger(ctx.personnes, ctx.classes, ctx.notes);
                console.succes("Données de démonstration chargées : " + etablissement.getPersonnes().size()
                        + " personnes, " + etablissement.getClasses().size() + " classes, "
                        + etablissement.getNotes().size() + " notes.");
            }
            new MenuPrincipal(ctx).lancer();
        } catch (FinDeSaisieException e) {
            console.println();
            console.println("Fin de la saisie : fermeture de l'application.");
        }
        console.println("Au revoir !");
    }
}
