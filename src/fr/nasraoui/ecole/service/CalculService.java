package fr.nasraoui.ecole.service;

import fr.nasraoui.ecole.model.Etablissement;
import fr.nasraoui.ecole.model.note.Matiere;
import fr.nasraoui.ecole.model.note.Note;
import fr.nasraoui.ecole.model.note.Periode;
import fr.nasraoui.ecole.model.scolaire.ClasseScolaire;
import fr.nasraoui.ecole.model.scolaire.Eleve;
import fr.nasraoui.ecole.util.Formatage;
import fr.nasraoui.ecole.util.Texte;

import java.util.*;

/**
 * UNIQUE endroit où les moyennes sont calculées.
 *
 * <p>Règles :
 * <ul>
 *   <li>moyenne d'une matière = somme(note x coefficient de la note) / somme(coefficients des notes) ;</li>
 *   <li>moyenne générale = somme(moyenne matière x coefficient matière) / somme(coefficients des matières
 *       qui ont au moins une note) ;</li>
 *   <li>une matière sans note est ignorée (jamais comptée comme 0) ;</li>
 *   <li>un élève sans aucune note n'a PAS de moyenne : on renvoie {@code Optional.empty()}, jamais 0 ;</li>
 *   <li>les calculs sont faits en pleine précision, l'arrondi (2 décimales) n'intervient qu'à l'affichage,
 *       au classement et pour l'appréciation.</li>
 * </ul></p>
 */
public class CalculService {
    private final Etablissement etablissement;
    private final NoteService noteService;

    public CalculService(Etablissement etablissement, NoteService noteService) {
        this.etablissement = etablissement;
        this.noteService = noteService;
    }

    // ---------- par matière ----------

    /** Toutes périodes confondues. */
    public Optional<Double> moyenneMatiere(Eleve eleve, Matiere matiere) {
        return moyenneMatiere(eleve, matiere, null);
    }

    /** {@code periode} null = toutes les périodes. */
    public Optional<Double> moyenneMatiere(Eleve eleve, Matiere matiere, Periode periode) {
        List<Note> notes = noteService.notesDe(eleve, matiere, periode);
        if (notes.isEmpty()) {
            return Optional.empty();
        }
        double somme = 0;
        double sommeCoef = 0;
        for (Note n : notes) {
            somme += n.getValeur() * n.getCoefficient();
            sommeCoef += n.getCoefficient();
        }
        return Optional.of(somme / sommeCoef);
    }

    /** Une entrée par matière de l'établissement (valeur vide si aucune note). */
    public Map<Matiere, Optional<Double>> moyennesParMatiere(Eleve eleve, Periode periode) {
        Map<Matiere, Optional<Double>> resultat = new LinkedHashMap<>();
        for (Matiere m : etablissement.getMatieres()) {
            resultat.put(m, moyenneMatiere(eleve, m, periode));
        }
        return resultat;
    }

    // ---------- générale ----------

    public Optional<Double> moyenneGenerale(Eleve eleve) {
        return moyenneGenerale(eleve, null);
    }

    public Optional<Double> moyenneGenerale(Eleve eleve, Periode periode) {
        double somme = 0;
        double sommeCoef = 0;
        for (Map.Entry<Matiere, Optional<Double>> e : moyennesParMatiere(eleve, periode).entrySet()) {
            if (e.getValue().isPresent()) {
                somme += e.getValue().get() * e.getKey().getCoefficient();
                sommeCoef += e.getKey().getCoefficient();
            }
        }
        return sommeCoef == 0 ? Optional.empty() : Optional.of(somme / sommeCoef);
    }

    // ---------- par classe ----------

    /**
     * Résultats des élèves d'une classe, du meilleur au moins bon ; les élèves sans moyenne sont placés
     * à la fin, sans rang. Classement "olympique" : deux élèves à égalité (moyennes arrondies identiques)
     * ont le même rang.
     */
    public List<ResultatEleve> resultatsClasse(ClasseScolaire classe, Periode periode) {
        List<Eleve> eleves = new ArrayList<>(classe.getEleves());
        Map<Eleve, Optional<Double>> moyennes = new LinkedHashMap<>();
        for (Eleve e : eleves) {
            moyennes.put(e, moyenneGenerale(e, periode));
        }
        eleves.sort(Comparator
                .comparing((Eleve e) -> moyennes.get(e).map(Formatage::arrondir).orElse(-1.0)).reversed()
                .thenComparing(e -> Texte.normaliser(e.getNom())));
        List<ResultatEleve> resultats = new ArrayList<>();
        for (Eleve e : eleves) {
            Optional<Double> moyenne = moyennes.get(e);
            Optional<Integer> rang = Optional.empty();
            if (moyenne.isPresent()) {
                double arrondie = Formatage.arrondir(moyenne.get());
                long meilleurs = moyennes.values().stream()
                        .filter(Optional::isPresent)
                        .filter(m -> Formatage.arrondir(m.get()) > arrondie).count();
                rang = Optional.of((int) meilleurs + 1);
            }
            resultats.add(new ResultatEleve(e, moyenne, rang));
        }
        return resultats;
    }

    /** Moyenne de la classe = moyenne des moyennes générales calculables de ses élèves. */
    public Optional<Double> moyenneClasse(ClasseScolaire classe, Periode periode) {
        return classe.getEleves().stream()
                .map(e -> moyenneGenerale(e, periode))
                .flatMap(Optional::stream)
                .mapToDouble(Double::doubleValue)
                .average().stream().boxed().findFirst();
    }

    public Optional<Integer> rang(Eleve eleve, Periode periode) {
        return eleve.getClasse()
                .flatMap(c -> resultatsClasse(c, periode).stream()
                        .filter(r -> r.eleve().equals(eleve)).findFirst())
                .flatMap(ResultatEleve::rang);
    }
}
