package fr.nasraoui.ecole.ui;

import fr.nasraoui.ecole.model.note.Matiere;
import fr.nasraoui.ecole.model.note.Periode;
import fr.nasraoui.ecole.model.scolaire.ClasseScolaire;
import fr.nasraoui.ecole.model.scolaire.Eleve;

/** Choix d'un élément existant (élève, classe, matière, période) avec ressaisie en cas d'erreur. */
public class Selecteur {
    private final ContexteApplication ctx;

    public Selecteur(ContexteApplication ctx) {
        this.ctx = ctx;
    }

    public Eleve choisirEleve() {
        Console c = ctx.console;
        c.println("Élèves existants :");
        for (Eleve e : ctx.personnes.eleves()) {
            c.println("  " + e.getId() + "  " + e.getNomComplet()
                    + e.getClasse().map(cl -> "  (" + cl.getCode() + ")").orElse("  (sans classe)"));
        }
        return c.lire("Identifiant de l'élève (ex. ELV001) : ", ctx.personnes::trouverEleve);
    }

    public ClasseScolaire choisirClasse() {
        Console c = ctx.console;
        c.println("Classes existantes :");
        for (ClasseScolaire cl : ctx.classes.lister()) {
            c.println("  " + cl);
        }
        return c.lire("Code de la classe (ex. 6A) : ", ctx.classes::trouver);
    }

    public Matiere choisirMatiere() {
        Console c = ctx.console;
        c.println("Matières : " + ctx.notes.matieres());
        return c.lire("Nom de la matière : ", ctx.notes::trouverMatiere);
    }

    /** Période obligatoire (1 à 3). */
    public Periode choisirPeriode() {
        ctx.console.println("Périodes : 1 = Trimestre 1, 2 = Trimestre 2, 3 = Trimestre 3");
        int choix = ctx.console.lireChoix("Période (1-3) : ", 1, 3);
        return Periode.values()[choix - 1];
    }

    /** Période facultative : 0 = toutes les périodes (renvoie null). */
    public Periode choisirPeriodeOuToutes() {
        ctx.console.println("Périodes : 0 = toutes, 1 = Trimestre 1, 2 = Trimestre 2, 3 = Trimestre 3");
        int choix = ctx.console.lireChoix("Période (0-3) : ", 0, 3);
        return choix == 0 ? null : Periode.values()[choix - 1];
    }
}
