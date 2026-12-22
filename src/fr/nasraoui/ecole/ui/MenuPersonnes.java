package fr.nasraoui.ecole.ui;

import fr.nasraoui.ecole.model.personne.Personne;

import java.util.List;

/** Option 1 : consulter, rechercher et ajouter des personnes (personnel ou élèves). */
class MenuPersonnes extends MenuBase {
    private final MenuPersonnel menuPersonnel;
    private final MenuEleves menuEleves;

    MenuPersonnes(ContexteApplication ctx, MenuPersonnel menuPersonnel, MenuEleves menuEleves) {
        super(ctx);
        this.menuPersonnel = menuPersonnel;
        this.menuEleves = menuEleves;
    }

    void afficher() {
        boucle("PERSONNES",
                new String[]{"Lister toutes les personnes", "Rechercher une personne", "Ajouter une personne"},
                new Runnable[]{this::lister, this::rechercher, this::ajouter});
    }

    private void lister() {
        List<Personne> toutes = ctx.personnes.toutes();
        console.println(toutes.size() + " personne(s) :");
        toutes.forEach(p -> console.println("  " + p)); // toString() polymorphe
    }

    private void rechercher() {
        String terme = console.lire("Nom, prénom ou identifiant à rechercher : ",
                s -> fr.nasraoui.ecole.util.Validation.texteObligatoire(s, "Recherche", 50));
        List<Personne> trouvees = ctx.personnes.rechercher(terme);
        if (trouvees.isEmpty()) {
            console.println("Aucune personne ne correspond à \"" + terme + "\".");
        } else {
            console.println(trouvees.size() + " résultat(s) :");
            trouvees.forEach(p -> console.println("  " + p));
        }
    }

    private void ajouter() {
        console.println("Catégorie : 1 = membre du personnel, 2 = élève");
        int choix = console.lireChoix("Votre choix : ", 1, 2);
        if (choix == 1) {
            menuPersonnel.saisirPersonnel();
        } else {
            menuEleves.saisirEleve();
        }
    }
}
