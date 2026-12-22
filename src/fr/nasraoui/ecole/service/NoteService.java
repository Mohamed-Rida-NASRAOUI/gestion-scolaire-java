package fr.nasraoui.ecole.service;

import fr.nasraoui.ecole.exception.ElementIntrouvableException;
import fr.nasraoui.ecole.exception.RegleGestionException;
import fr.nasraoui.ecole.model.Etablissement;
import fr.nasraoui.ecole.model.note.Matiere;
import fr.nasraoui.ecole.model.note.Note;
import fr.nasraoui.ecole.model.note.Periode;
import fr.nasraoui.ecole.model.scolaire.Eleve;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** Matières et notes : saisie (avec validation) et consultation. */
public class NoteService {
    private final Etablissement etablissement;

    public NoteService(Etablissement etablissement) {
        this.etablissement = etablissement;
    }

    // ---------- matières ----------

    public Matiere creerMatiere(String nom, double coefficient) {
        Matiere matiere = new Matiere(nom, coefficient);
        etablissement.ajouterMatiere(matiere);
        return matiere;
    }

    /** Surcharge : coefficient 1. */
    public Matiere creerMatiere(String nom) {
        return creerMatiere(nom, 1.0);
    }

    public List<Matiere> matieres() {
        return etablissement.getMatieres();
    }

    public Matiere trouverMatiere(String nom) {
        return etablissement.trouverMatiere(nom).orElseThrow(
                () -> new ElementIntrouvableException("Matière introuvable : \"" + nom + "\"."));
    }

    // ---------- notes : saisie (3 variantes surchargées) ----------

    public Note ajouterNote(Eleve eleve, Matiere matiere, Periode periode, String intitule,
                            LocalDate date, double valeur, double coefficient) {
        verifierEnregistres(eleve, matiere);
        Note note = new Note(eleve, matiere, periode, intitule, date, valeur, coefficient); // valide
        etablissement.ajouterNote(note);
        return note;
    }

    /** Surcharge : date du jour. */
    public Note ajouterNote(Eleve eleve, Matiere matiere, Periode periode, String intitule,
                            double valeur, double coefficient) {
        return ajouterNote(eleve, matiere, periode, intitule, LocalDate.now(), valeur, coefficient);
    }

    /** Surcharge : date du jour, coefficient 1. */
    public Note ajouterNote(Eleve eleve, Matiere matiere, Periode periode, String intitule, double valeur) {
        return ajouterNote(eleve, matiere, periode, intitule, valeur, 1.0);
    }

    private void verifierEnregistres(Eleve eleve, Matiere matiere) {
        if (eleve == null || etablissement.trouverPersonne(eleve.getId()).isEmpty()) {
            throw new RegleGestionException("L'élève n'est pas enregistré dans l'établissement.");
        }
        if (matiere == null || etablissement.trouverMatiere(matiere.getNom()).isEmpty()) {
            throw new RegleGestionException("La matière n'est pas enregistrée dans l'établissement.");
        }
    }

    // ---------- notes : consultation (surchargées) ----------

    public List<Note> notesDe(Eleve eleve) {
        return notesDe(eleve, null, null);
    }

    public List<Note> notesDe(Eleve eleve, Periode periode) {
        return notesDe(eleve, null, periode);
    }

    /** {@code matiere} ou {@code periode} à null = pas de filtre sur ce critère. */
    public List<Note> notesDe(Eleve eleve, Matiere matiere, Periode periode) {
        return etablissement.getNotes().stream()
                .filter(n -> n.getEleve().equals(eleve))
                .filter(n -> matiere == null || n.getMatiere().equals(matiere))
                .filter(n -> periode == null || n.getPeriode() == periode)
                .sorted(Comparator.comparing(Note::getDate))
                .collect(Collectors.toList());
    }
}
