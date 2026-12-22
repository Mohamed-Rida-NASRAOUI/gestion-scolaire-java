package fr.nasraoui.ecole.model;

import fr.nasraoui.ecole.exception.DonneeInvalideException;
import fr.nasraoui.ecole.exception.RegleGestionException;
import fr.nasraoui.ecole.model.note.Matiere;
import fr.nasraoui.ecole.model.note.Note;
import fr.nasraoui.ecole.model.personne.Personne;
import fr.nasraoui.ecole.model.scolaire.ClasseScolaire;
import fr.nasraoui.ecole.util.Texte;
import fr.nasraoui.ecole.util.Validation;

import java.util.*;

/**
 * L'établissement : il contient les personnes, les classes, les matières et les notes.
 * Il ne fait que stocker et garantir l'unicité ; les traitements sont dans le package service.
 */
public class Etablissement {
    private final String nom;
    private final Map<String, Personne> personnes = new LinkedHashMap<>();
    private final Map<String, ClasseScolaire> classes = new LinkedHashMap<>();
    private final Map<String, Matiere> matieres = new LinkedHashMap<>();
    private final List<Note> notes = new ArrayList<>();
    private final Map<String, Integer> compteurs = new HashMap<>();

    public Etablissement(String nom) {
        this.nom = Validation.texteObligatoire(nom, "Nom de l'établissement", 80);
    }

    public String getNom() {
        return nom;
    }

    /** Génère un identifiant libre : ELV001, ELV002... */
    public String prochainId(String prefixe) {
        String id;
        do {
            int numero = compteurs.merge(prefixe, 1, Integer::sum);
            id = prefixe + String.format("%03d", numero);
        } while (personnes.containsKey(id) || classes.containsKey(id));
        return id;
    }

    // ---------- personnes ----------

    public void ajouterPersonne(Personne personne) {
        if (personne == null) {
            throw new DonneeInvalideException("Personne obligatoire.");
        }
        if (personnes.containsKey(personne.getId())) {
            throw new RegleGestionException("Une personne avec l'identifiant " + personne.getId() + " existe déjà.");
        }
        personnes.put(personne.getId(), personne);
    }

    public Optional<Personne> trouverPersonne(String id) {
        return id == null ? Optional.empty() : Optional.ofNullable(personnes.get(id.trim().toUpperCase(Locale.ROOT)));
    }

    public List<Personne> getPersonnes() {
        return Collections.unmodifiableList(new ArrayList<>(personnes.values()));
    }

    // ---------- classes ----------

    public void ajouterClasse(ClasseScolaire classe) {
        if (classe == null) {
            throw new DonneeInvalideException("Classe obligatoire.");
        }
        boolean codeDejaPris = classes.values().stream()
                .anyMatch(c -> Texte.normaliser(c.getCode()).equals(Texte.normaliser(classe.getCode())));
        if (codeDejaPris || classes.containsKey(classe.getId())) {
            throw new RegleGestionException("Une classe " + classe.getCode() + " existe déjà.");
        }
        classes.put(classe.getId(), classe);
    }

    /** Recherche par code ("6A") ou par identifiant ("CLS001"). */
    public Optional<ClasseScolaire> trouverClasse(String codeOuId) {
        String recherche = Texte.normaliser(codeOuId);
        return classes.values().stream()
                .filter(c -> Texte.normaliser(c.getCode()).equals(recherche)
                        || Texte.normaliser(c.getId()).equals(recherche))
                .findFirst();
    }

    public List<ClasseScolaire> getClasses() {
        return Collections.unmodifiableList(new ArrayList<>(classes.values()));
    }

    // ---------- matières ----------

    public void ajouterMatiere(Matiere matiere) {
        if (matiere == null) {
            throw new DonneeInvalideException("Matière obligatoire.");
        }
        String cle = Texte.normaliser(matiere.getNom());
        if (matieres.containsKey(cle)) {
            throw new RegleGestionException("La matière " + matiere.getNom() + " existe déjà.");
        }
        matieres.put(cle, matiere);
    }

    public Optional<Matiere> trouverMatiere(String nom) {
        return Optional.ofNullable(matieres.get(Texte.normaliser(nom)));
    }

    public List<Matiere> getMatieres() {
        return Collections.unmodifiableList(new ArrayList<>(matieres.values()));
    }

    // ---------- notes ----------

    public void ajouterNote(Note note) {
        if (note == null) {
            throw new DonneeInvalideException("Note obligatoire.");
        }
        notes.add(note);
    }

    public List<Note> getNotes() {
        return Collections.unmodifiableList(notes);
    }
}
