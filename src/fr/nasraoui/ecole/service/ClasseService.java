package fr.nasraoui.ecole.service;

import fr.nasraoui.ecole.exception.DonneeInvalideException;
import fr.nasraoui.ecole.exception.ElementIntrouvableException;
import fr.nasraoui.ecole.exception.RegleGestionException;
import fr.nasraoui.ecole.model.Etablissement;
import fr.nasraoui.ecole.model.scolaire.ClasseScolaire;
import fr.nasraoui.ecole.model.scolaire.Eleve;
import fr.nasraoui.ecole.model.scolaire.Niveau;
import fr.nasraoui.ecole.util.Validation;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** Création des classes et affectation des élèves. */
public class ClasseService {
    private final Etablissement etablissement;

    public ClasseService(Etablissement etablissement) {
        this.etablissement = etablissement;
    }

    public ClasseScolaire creerClasse(String code, Niveau niveau) {
        String codePropre = Validation.texteObligatoire(code, "Code de classe", 20);
        if (!codePropre.matches("[\\p{L}0-9 \\-]+")) {
            throw new DonneeInvalideException("Code de classe invalide : lettres, chiffres, espaces et tirets uniquement.");
        }
        ClasseScolaire classe = new ClasseScolaire(etablissement.prochainId("CLS"), codePropre.toUpperCase(), niveau);
        etablissement.ajouterClasse(classe);
        return classe;
    }

    /** Surcharge : niveau saisi en texte. Un niveau non autorisé est refusé. */
    public ClasseScolaire creerClasse(String code, String niveauSaisi) {
        return creerClasse(code, Niveau.depuisLibelle(niveauSaisi));
    }

    public List<ClasseScolaire> lister() {
        return etablissement.getClasses().stream()
                .sorted(Comparator.comparing(ClasseScolaire::getNiveau).thenComparing(ClasseScolaire::getCode))
                .collect(Collectors.toList());
    }

    public ClasseScolaire trouver(String codeOuId) {
        return etablissement.trouverClasse(codeOuId).orElseThrow(
                () -> new ElementIntrouvableException("Classe introuvable : \"" + codeOuId + "\"."));
    }

    public void affecter(Eleve eleve, ClasseScolaire classe) {
        classe.ajouterEleve(eleve); // les règles sont contrôlées dans le modèle
    }

    public ClasseScolaire retirer(Eleve eleve) {
        ClasseScolaire classe = eleve.getClasse().orElseThrow(
                () -> new RegleGestionException(eleve.getNomComplet() + " n'est affecté(e) à aucune classe."));
        classe.retirerEleve(eleve);
        return classe;
    }

    public Optional<ClasseScolaire> classeDe(Eleve eleve) {
        return eleve.getClasse();
    }
}
