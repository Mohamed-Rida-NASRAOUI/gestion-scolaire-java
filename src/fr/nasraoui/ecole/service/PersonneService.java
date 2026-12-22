package fr.nasraoui.ecole.service;

import fr.nasraoui.ecole.exception.ElementIntrouvableException;
import fr.nasraoui.ecole.exception.RegleGestionException;
import fr.nasraoui.ecole.model.Etablissement;
import fr.nasraoui.ecole.model.personne.*;
import fr.nasraoui.ecole.model.scolaire.*;
import fr.nasraoui.ecole.util.Texte;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** Création, recherche et consultation des personnes (personnel et élèves). */
public class PersonneService {
    private static final Comparator<Personne> PAR_NOM =
            Comparator.comparing((Personne p) -> Texte.normaliser(p.getNom()))
                    .thenComparing(p -> Texte.normaliser(p.getPrenom()));

    private final Etablissement etablissement;

    public PersonneService(Etablissement etablissement) {
        this.etablissement = etablissement;
    }

    // ---------- création : élèves ----------

    public Eleve creerEleve(String nom, String prenom, LocalDate naissance, TypeEleve type, String amenagements) {
        String id = etablissement.prochainId("ELV");
        boolean handicap = amenagements != null && !amenagements.trim().isEmpty();
        Eleve eleve;
        switch (type) {
            case DELEGUE:
                eleve = handicap ? new DelegueClasse(id, nom, prenom, naissance, amenagements)
                        : new DelegueClasse(id, nom, prenom, naissance);
                break;
            case SUPPLEANT:
                eleve = handicap ? new DelegueSuppleant(id, nom, prenom, naissance, amenagements)
                        : new DelegueSuppleant(id, nom, prenom, naissance);
                break;
            default:
                eleve = handicap ? new Eleve(id, nom, prenom, naissance, amenagements)
                        : new Eleve(id, nom, prenom, naissance);
        }
        etablissement.ajouterPersonne(eleve);
        return eleve;
    }

    /** Surcharge : élève ordinaire sans handicap. */
    public Eleve creerEleve(String nom, String prenom, LocalDate naissance) {
        return creerEleve(nom, prenom, naissance, TypeEleve.ORDINAIRE, null);
    }

    // ---------- création : personnel ----------

    public PersonnelAdministratif creerPersonnelAdministratif(String nom, String prenom, String service) {
        PersonnelAdministratif p = new PersonnelAdministratif(etablissement.prochainId("ADM"), nom, prenom, service);
        etablissement.ajouterPersonne(p);
        return p;
    }

    public Professeur creerProfesseur(String nom, String prenom, String matiere) {
        Professeur p = new Professeur(etablissement.prochainId("PRO"), nom, prenom, matiere);
        etablissement.ajouterPersonne(p);
        return p;
    }

    public ProfesseurPrincipal creerProfesseurPrincipal(String nom, String prenom, String matiere, String codeClasse) {
        ClasseScolaire classe = etablissement.trouverClasse(codeClasse).orElseThrow(
                () -> new ElementIntrouvableException("Classe introuvable : " + codeClasse + "."));
        boolean dejaPris = etablissement.getPersonnes().stream()
                .filter(p -> p instanceof ProfesseurPrincipal)
                .map(p -> (ProfesseurPrincipal) p)
                .anyMatch(pp -> pp.getClasseResponsable().equalsIgnoreCase(classe.getCode()));
        if (dejaPris) {
            throw new RegleGestionException("La classe " + classe.getCode() + " a déjà un professeur principal.");
        }
        ProfesseurPrincipal p = new ProfesseurPrincipal(etablissement.prochainId("PRO"), nom, prenom, matiere, classe.getCode());
        etablissement.ajouterPersonne(p);
        return p;
    }

    public Proviseur creerProviseur(String nom, String prenom) {
        boolean existe = etablissement.getPersonnes().stream().anyMatch(p -> p instanceof Proviseur);
        if (existe) {
            throw new RegleGestionException("L'établissement a déjà un proviseur.");
        }
        Proviseur p = new Proviseur(etablissement.prochainId("PRV"), nom, prenom);
        etablissement.ajouterPersonne(p);
        return p;
    }

    // ---------- consultation ----------

    public List<Personne> toutes() {
        return etablissement.getPersonnes().stream().sorted(PAR_NOM).collect(Collectors.toList());
    }

    public List<Eleve> eleves() {
        return etablissement.getPersonnes().stream()
                .filter(p -> p instanceof Eleve).map(p -> (Eleve) p)
                .sorted(PAR_NOM).collect(Collectors.toList());
    }

    public List<MembrePersonnel> personnel() {
        return etablissement.getPersonnes().stream()
                .filter(p -> p instanceof MembrePersonnel).map(p -> (MembrePersonnel) p)
                .sorted(PAR_NOM).collect(Collectors.toList());
    }

    public Personne trouverParId(String id) {
        return etablissement.trouverPersonne(id).orElseThrow(
                () -> new ElementIntrouvableException("Aucune personne avec l'identifiant \"" + id + "\"."));
    }

    public Eleve trouverEleve(String id) {
        Personne p = trouverParId(id);
        if (!(p instanceof Eleve)) {
            throw new ElementIntrouvableException(p.getNomComplet() + " n'est pas un élève (" + p.getRole() + ").");
        }
        return (Eleve) p;
    }

    /** Recherche par identifiant, nom ou prénom (sans tenir compte de la casse ni des accents). */
    public List<Personne> rechercher(String terme) {
        String t = Texte.normaliser(terme);
        return etablissement.getPersonnes().stream()
                .filter(p -> Texte.normaliser(p.getId()).contains(t)
                        || Texte.normaliser(p.getNom()).contains(t)
                        || Texte.normaliser(p.getPrenom()).contains(t)
                        || Texte.normaliser(p.getNomComplet()).contains(t))
                .sorted(PAR_NOM).collect(Collectors.toList());
    }
}
