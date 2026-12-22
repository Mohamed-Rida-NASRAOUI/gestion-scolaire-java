package fr.nasraoui.ecole.ui;

import fr.nasraoui.ecole.model.scolaire.ClasseScolaire;
import fr.nasraoui.ecole.model.scolaire.Eleve;
import fr.nasraoui.ecole.model.scolaire.Niveau;

/** Options 4 (classes) et 5 (affectations des élèves). */
class MenuClasses extends MenuBase {
    MenuClasses(ContexteApplication ctx) {
        super(ctx);
    }

    void afficherClasses() {
        boucle("CLASSES",
                new String[]{"Afficher les classes", "Créer une classe", "Afficher les élèves d'une classe"},
                new Runnable[]{this::lister, this::creer, this::afficherEleves});
    }

    void afficherAffectations() {
        boucle("AFFECTATIONS",
                new String[]{"Affecter un élève à une classe", "Retirer un élève de sa classe",
                        "Consulter la classe d'un élève"},
                new Runnable[]{this::affecter, this::retirer, this::consulterClasseEleve});
    }

    private void lister() {
        if (ctx.classes.lister().isEmpty()) {
            console.println("Aucune classe pour le moment.");
        }
        ctx.classes.lister().forEach(c -> console.println("  " + c));
    }

    private void creer() {
        console.println("(tapez 'annuler' pour abandonner)");
        String code = console.lire("Code de la classe (ex. 5B, 1ERE2) : ", s -> s);
        Niveau niveau = console.lire("Niveau (6e, 5e, 4e, 3e, Seconde, Première, Terminale) : ", Niveau::depuisLibelle);
        ClasseScolaire cree = ctx.classes.creerClasse(code, niveau);
        console.succes("Classe créée : " + cree);
    }

    private void afficherEleves() {
        ClasseScolaire classe = selecteur.choisirClasse();
        console.println("Classe " + classe);
        if (classe.getEleves().isEmpty()) {
            console.println("  (aucun élève)");
        }
        classe.getEleves().forEach(e -> console.println("  " + e));
    }

    private void affecter() {
        Eleve eleve = selecteur.choisirEleve();
        ClasseScolaire classe = selecteur.choisirClasse();
        ctx.classes.affecter(eleve, classe);
        console.succes(eleve.getNomComplet() + " est affecté(e) à la classe " + classe.getCode() + ".");
    }

    private void retirer() {
        Eleve eleve = selecteur.choisirEleve();
        ClasseScolaire ancienne = ctx.classes.retirer(eleve);
        console.succes(eleve.getNomComplet() + " a été retiré(e) de la classe " + ancienne.getCode() + ".");
    }

    private void consulterClasseEleve() {
        Eleve eleve = selecteur.choisirEleve();
        console.println(ctx.classes.classeDe(eleve)
                .map(c -> eleve.getNomComplet() + " est dans la classe " + c + ".")
                .orElse(eleve.getNomComplet() + " n'est affecté(e) à aucune classe."));
    }
}
