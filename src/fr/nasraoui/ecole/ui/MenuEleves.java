package fr.nasraoui.ecole.ui;

import fr.nasraoui.ecole.model.scolaire.Eleve;
import fr.nasraoui.ecole.model.scolaire.TypeEleve;
import fr.nasraoui.ecole.util.Validation;

import java.time.LocalDate;
import java.util.List;

/** Option 3 : ajouter et consulter les élèves. */
class MenuEleves extends MenuBase {
    MenuEleves(ContexteApplication ctx) {
        super(ctx);
    }

    void afficher() {
        boucle("ÉLÈVES",
                new String[]{"Lister les élèves", "Consulter un élève", "Ajouter un élève",
                        "Déclarer / retirer une situation de handicap"},
                new Runnable[]{this::lister, this::consulter, this::saisirEleve, this::modifierHandicap});
    }

    private void lister() {
        List<Eleve> eleves = ctx.personnes.eleves();
        console.println(eleves.size() + " élève(s) :");
        eleves.forEach(e -> console.println("  " + e));
    }

    private void consulter() {
        Eleve eleve = selecteur.choisirEleve();
        console.println(eleve.toString());
    }

    void saisirEleve() {
        console.println("(tapez 'annuler' pour abandonner)");
        String nom = console.lire("Nom : ", s -> Validation.nomPropre(s, "Nom"));
        String prenom = console.lire("Prénom : ", s -> Validation.nomPropre(s, "Prénom"));
        LocalDate naissance = console.lire("Date de naissance (JJ/MM/AAAA) : ",
                s -> Validation.dateNaissance(Validation.date(s)));
        console.println("Rôle : 1 = élève ordinaire, 2 = délégué de classe, 3 = délégué suppléant");
        int role = console.lireChoix("Rôle (1-3) : ", 1, 3);
        String amenagements = console.lireLigne("Aménagements si situation de handicap (laisser vide sinon) : ");
        if (amenagements.equalsIgnoreCase("annuler")) {
            throw new fr.nasraoui.ecole.exception.OperationAnnuleeException();
        }
        Eleve cree = ctx.personnes.creerEleve(nom, prenom, naissance, TypeEleve.values()[role - 1], amenagements);
        console.succes("Ajouté : " + cree);
    }

    private void modifierHandicap() {
        Eleve eleve = selecteur.choisirEleve();
        if (eleve.isEnSituationDeHandicap()) {
            console.println("Aménagements actuels : " + eleve.getAmenagements());
            if (console.confirmer("Retirer la situation de handicap ?")) {
                eleve.retirerHandicap();
                console.succes("Situation de handicap retirée pour " + eleve.getNomComplet() + ".");
            }
        } else {
            String amenagements = console.lire("Aménagements : ",
                    s -> Validation.texteObligatoire(s, "Aménagements", 100));
            eleve.declarerHandicap(amenagements);
            console.succes("Situation de handicap enregistrée pour " + eleve.getNomComplet() + ".");
        }
    }
}
