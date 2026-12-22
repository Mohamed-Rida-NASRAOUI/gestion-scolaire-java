package fr.nasraoui.ecole.ui;

import fr.nasraoui.ecole.model.note.Matiere;
import fr.nasraoui.ecole.model.note.Periode;
import fr.nasraoui.ecole.model.scolaire.ClasseScolaire;
import fr.nasraoui.ecole.model.scolaire.Eleve;
import fr.nasraoui.ecole.service.Appreciation;
import fr.nasraoui.ecole.service.ResultatEleve;
import fr.nasraoui.ecole.util.Formatage;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Options 7 (moyennes), 8 (bulletin) et 9 (statistiques). */
class MenuMoyennes extends MenuBase {
    MenuMoyennes(ContexteApplication ctx) {
        super(ctx);
    }

    void afficher() {
        boucle("MOYENNES",
                new String[]{"Moyenne d'un élève dans une matière", "Moyennes par matière et moyenne générale d'un élève",
                        "Moyennes et classement d'une classe"},
                new Runnable[]{this::moyenneMatiere, this::moyenneEleve, this::moyennesClasse});
    }

    private String libellePeriode(Periode p) {
        return p == null ? "toutes périodes" : p.getLibelle();
    }

    private void moyenneMatiere() {
        Eleve eleve = selecteur.choisirEleve();
        Matiere matiere = selecteur.choisirMatiere();
        Periode periode = selecteur.choisirPeriodeOuToutes();
        Optional<Double> moyenne = ctx.calculs.moyenneMatiere(eleve, matiere, periode);
        console.println(eleve.getNomComplet() + " - " + matiere + " (" + libellePeriode(periode) + ") : "
                + Formatage.moyenne(moyenne, "Aucune note dans cette matière") + (moyenne.isPresent() ? " / 20" : ""));
    }

    private void moyenneEleve() {
        Eleve eleve = selecteur.choisirEleve();
        Periode periode = selecteur.choisirPeriodeOuToutes();
        console.println("Moyennes de " + eleve.getNomComplet() + " (" + libellePeriode(periode) + ") :");
        for (Map.Entry<Matiere, Optional<Double>> e : ctx.calculs.moyennesParMatiere(eleve, periode).entrySet()) {
            console.println(String.format("  %-26s %s", e.getKey().getNom(), Formatage.moyenne(e.getValue(), "Aucune note")));
        }
        Optional<Double> generale = ctx.calculs.moyenneGenerale(eleve, periode);
        console.println("  Moyenne générale : " + Formatage.moyenne(generale) + (generale.isPresent() ? " / 20" : ""));
    }

    private void moyennesClasse() {
        ClasseScolaire classe = selecteur.choisirClasse();
        Periode periode = selecteur.choisirPeriodeOuToutes();
        List<ResultatEleve> resultats = ctx.calculs.resultatsClasse(classe, periode);
        console.println("Classe " + classe.getCode() + " (" + libellePeriode(periode) + ") :");
        if (resultats.isEmpty()) {
            console.println("  (aucun élève dans cette classe)");
        }
        for (ResultatEleve r : resultats) {
            console.println(String.format("  %-4s %-28s %s",
                    r.rang().map(n -> n + ".").orElse("-"), r.eleve().getNomComplet(), Formatage.moyenne(r.moyenne())));
        }
        console.println("  Moyenne de la classe : " + Formatage.moyenne(ctx.calculs.moyenneClasse(classe, periode)));
    }

    /** Option 8. */
    void genererBulletin() {
        Eleve eleve = selecteur.choisirEleve();
        Periode periode = selecteur.choisirPeriode();
        console.println();
        console.println(ctx.bulletins.genererBulletin(eleve, periode));
    }

    /** Option 9. */
    void afficherStatistiques() {
        console.titre("STATISTIQUES");
        ctx.statistiques.rapport().forEach(console::println);
        console.println("Seuils d'appréciation utilisés dans les bulletins :");
        for (Appreciation a : Appreciation.values()) {
            console.println("  moyenne >= " + Formatage.nombre(a.getSeuilMinimum()) + " : " + a.getTexte());
        }
    }
}
