package fr.nasraoui.ecole.ui;

/** Menu principal : une entrée par fonctionnalité demandée dans le sujet (1 à 10). */
public class MenuPrincipal extends MenuBase {
    private final MenuPersonnes personnes;
    private final MenuPersonnel personnel;
    private final MenuEleves eleves;
    private final MenuClasses classes;
    private final MenuNotes notes;
    private final MenuMoyennes moyennes;

    public MenuPrincipal(ContexteApplication ctx) {
        super(ctx);
        this.personnel = new MenuPersonnel(ctx);
        this.eleves = new MenuEleves(ctx);
        this.personnes = new MenuPersonnes(ctx, personnel, eleves);
        this.classes = new MenuClasses(ctx);
        this.notes = new MenuNotes(ctx);
        this.moyennes = new MenuMoyennes(ctx);
    }

    public void lancer() {
        String[] options = {
                "Ajouter et consulter les personnes",
                "Ajouter et consulter les membres du personnel",
                "Ajouter et consulter les élèves",
                "Créer et afficher les classes",
                "Affecter un élève à une classe",
                "Ajouter et consulter les notes",
                "Calculer et afficher les moyennes",
                "Générer un bulletin scolaire",
                "Afficher des statistiques sur l'établissement",
                "Quitter l'application"};
        Runnable[] actions = {
                personnes::afficher, personnel::afficher, eleves::afficher, classes::afficherClasses,
                classes::afficherAffectations, notes::afficher, moyennes::afficher,
                moyennes::genererBulletin, moyennes::afficherStatistiques};
        while (true) {
            console.titre("MENU PRINCIPAL - " + ctx.etablissement.getNom());
            for (int i = 0; i < options.length; i++) {
                console.println("  " + (i + 1) + ". " + options[i]);
            }
            int choix = console.lireChoix("Votre choix : ", 1, options.length);
            if (choix == options.length) {
                return;
            }
            executer(actions[choix - 1]);
        }
    }
}
