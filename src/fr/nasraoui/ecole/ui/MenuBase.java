package fr.nasraoui.ecole.ui;

import fr.nasraoui.ecole.exception.FinDeSaisieException;
import fr.nasraoui.ecole.exception.GestionScolaireException;
import fr.nasraoui.ecole.exception.OperationAnnuleeException;

/** Comportement commun des menus : affichage, choix, exécution protégée des actions. */
abstract class MenuBase {
    protected final ContexteApplication ctx;
    protected final Console console;
    protected final Selecteur selecteur;

    protected MenuBase(ContexteApplication ctx) {
        this.ctx = ctx;
        this.console = ctx.console;
        this.selecteur = new Selecteur(ctx);
    }

    /** Affiche le menu en boucle jusqu'à "0. Retour". */
    protected void boucle(String titre, String[] options, Runnable[] actions) {
        while (true) {
            console.titre(titre);
            for (int i = 0; i < options.length; i++) {
                console.println("  " + (i + 1) + ". " + options[i]);
            }
            console.println("  0. Retour au menu précédent");
            int choix = console.lireChoix("Votre choix : ", 0, options.length);
            if (choix == 0) {
                return;
            }
            executer(actions[choix - 1]);
        }
    }

    /** Une erreur dans une action affiche un message clair et ramène au menu, sans fermer le programme. */
    protected void executer(Runnable action) {
        try {
            action.run();
        } catch (OperationAnnuleeException e) {
            console.println("Opération annulée.");
        } catch (FinDeSaisieException e) {
            throw e;
        } catch (GestionScolaireException e) {
            console.erreur(e.getMessage());
        } catch (RuntimeException e) {
            console.erreur("Erreur inattendue : " + e);
        }
    }
}
