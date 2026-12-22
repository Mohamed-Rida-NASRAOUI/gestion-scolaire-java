package fr.nasraoui.ecole.ui;

import fr.nasraoui.ecole.model.personne.MembrePersonnel;
import fr.nasraoui.ecole.util.Validation;

import java.util.List;

/** Option 2 : ajouter et consulter les membres du personnel. */
class MenuPersonnel extends MenuBase {
    MenuPersonnel(ContexteApplication ctx) {
        super(ctx);
    }

    void afficher() {
        boucle("PERSONNEL",
                new String[]{"Lister le personnel", "Ajouter un membre du personnel"},
                new Runnable[]{this::lister, this::saisirPersonnel});
    }

    private void lister() {
        List<MembrePersonnel> personnel = ctx.personnes.personnel();
        console.println(personnel.size() + " membre(s) du personnel :");
        personnel.forEach(p -> console.println("  " + p));
    }

    void saisirPersonnel() {
        console.println("(tapez 'annuler' pour abandonner)");
        console.println("Catégorie : 1 = personnel administratif, 2 = professeur, 3 = professeur principal, 4 = proviseur");
        int categorie = console.lireChoix("Catégorie (1-4) : ", 1, 4);
        String nom = console.lire("Nom : ", s -> Validation.nomPropre(s, "Nom"));
        String prenom = console.lire("Prénom : ", s -> Validation.nomPropre(s, "Prénom"));
        MembrePersonnel cree;
        switch (categorie) {
            case 1: {
                String service = console.lire("Service (ex. Secrétariat) : ", s -> Validation.texteObligatoire(s, "Service", 50));
                cree = ctx.personnes.creerPersonnelAdministratif(nom, prenom, service);
                break;
            }
            case 2: {
                String matiere = console.lire("Matière enseignée : ", s -> Validation.texteObligatoire(s, "Matière", 50));
                cree = ctx.personnes.creerProfesseur(nom, prenom, matiere);
                break;
            }
            case 3: {
                String matiere = console.lire("Matière enseignée : ", s -> Validation.texteObligatoire(s, "Matière", 50));
                String classe = selecteur.choisirClasse().getCode();
                cree = ctx.personnes.creerProfesseurPrincipal(nom, prenom, matiere, classe);
                break;
            }
            default:
                cree = ctx.personnes.creerProviseur(nom, prenom);
        }
        console.succes("Ajouté : " + cree);
    }
}
