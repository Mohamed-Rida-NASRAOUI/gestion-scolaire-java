package fr.nasraoui.ecole.ui;

import fr.nasraoui.ecole.model.note.Matiere;
import fr.nasraoui.ecole.model.note.Note;
import fr.nasraoui.ecole.model.note.Periode;
import fr.nasraoui.ecole.model.scolaire.Eleve;
import fr.nasraoui.ecole.util.Validation;

import java.time.LocalDate;
import java.util.List;

/** Option 6 : matières et notes. */
class MenuNotes extends MenuBase {
    MenuNotes(ContexteApplication ctx) {
        super(ctx);
    }

    void afficher() {
        boucle("NOTES",
                new String[]{"Lister les matières", "Créer une matière", "Ajouter une note", "Consulter les notes d'un élève"},
                new Runnable[]{this::listerMatieres, this::creerMatiere, this::ajouterNote, this::consulterNotes});
    }

    private void listerMatieres() {
        ctx.notes.matieres().forEach(m -> console.println("  " + m.getNom() + " (coef. "
                + fr.nasraoui.ecole.util.Formatage.nombre(m.getCoefficient()) + ")"));
    }

    private void creerMatiere() {
        console.println("(tapez 'annuler' pour abandonner)");
        String nom = console.lire("Nom de la matière : ", s -> Validation.texteObligatoire(s, "Nom de la matière", 50));
        double coef = console.lire("Coefficient de la matière (> 0) : ",
                s -> Validation.coefficientStrictementPositif(Validation.decimal(s), "Coefficient"));
        Matiere cree = ctx.notes.creerMatiere(nom, coef);
        console.succes("Matière créée : " + cree);
    }

    private void ajouterNote() {
        console.println("(tapez 'annuler' pour abandonner)");
        Eleve eleve = selecteur.choisirEleve();
        Matiere matiere = selecteur.choisirMatiere();
        Periode periode = selecteur.choisirPeriode();
        String intitule = console.lire("Intitulé de l'évaluation : ", s -> Validation.texteObligatoire(s, "Intitulé", 60));
        double valeur = console.lire("Note sur 20 (0 à 20) : ", s -> Validation.noteSur20(Validation.decimal(s)));
        double coef = console.lire("Coefficient de la note (> 0) : ",
                s -> Validation.coefficientStrictementPositif(Validation.decimal(s), "Coefficient"));
        LocalDate date = console.lire("Date de l'évaluation (JJ/MM/AAAA) : ",
                s -> Validation.datePasseeOuAujourdhui(Validation.date(s), "Date de l'évaluation"));
        Note note = ctx.notes.ajouterNote(eleve, matiere, periode, intitule, date, valeur, coef);
        console.succes("Note enregistrée : " + note);
    }

    private void consulterNotes() {
        Eleve eleve = selecteur.choisirEleve();
        Periode periode = selecteur.choisirPeriodeOuToutes();
        List<Note> notes = ctx.notes.notesDe(eleve, periode);
        if (notes.isEmpty()) {
            console.println("Aucune note pour " + eleve.getNomComplet() + ".");
        } else {
            console.println(notes.size() + " note(s) pour " + eleve.getNomComplet() + " :");
            notes.forEach(n -> console.println("  " + n));
        }
    }
}
