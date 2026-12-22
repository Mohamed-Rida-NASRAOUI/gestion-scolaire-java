package fr.nasraoui.ecole.service;

import fr.nasraoui.ecole.model.Etablissement;
import fr.nasraoui.ecole.model.personne.Personne;
import fr.nasraoui.ecole.model.scolaire.ClasseScolaire;
import fr.nasraoui.ecole.model.scolaire.Cycle;
import fr.nasraoui.ecole.model.scolaire.Eleve;
import fr.nasraoui.ecole.util.Formatage;

import java.util.*;
import java.util.stream.Collectors;

/** Statistiques générales sur l'établissement. */
public class StatistiquesService {
    private final Etablissement etablissement;
    private final PersonneService personneService;
    private final CalculService calculService;

    public StatistiquesService(Etablissement etablissement, PersonneService personneService, CalculService calculService) {
        this.etablissement = etablissement;
        this.personneService = personneService;
        this.calculService = calculService;
    }

    public List<String> rapport() {
        List<String> lignes = new ArrayList<>();
        List<Eleve> eleves = personneService.eleves();

        lignes.add("Établissement : " + etablissement.getNom());
        lignes.add("Personnes enregistrées : " + etablissement.getPersonnes().size());

        // Regroupement par rôle : getRole() est polymorphe.
        Map<String, Long> parRole = etablissement.getPersonnes().stream()
                .collect(Collectors.groupingBy(Personne::getRole, TreeMap::new, Collectors.counting()));
        parRole.forEach((role, n) -> lignes.add("  - " + role + " : " + n));

        lignes.add("Classes : " + etablissement.getClasses().size()
                + " (collège : " + compterClasses(Cycle.COLLEGE) + ", lycée : " + compterClasses(Cycle.LYCEE) + ")");
        for (ClasseScolaire c : new ClasseService(etablissement).lister()) {
            lignes.add("  - " + c);
        }
        lignes.add("Élèves sans classe : " + eleves.stream().filter(e -> e.getClasse().isEmpty()).count());
        lignes.add("Élèves en situation de handicap : " + eleves.stream().filter(Eleve::isEnSituationDeHandicap).count());
        lignes.add("Matières : " + etablissement.getMatieres().size() + " - Notes saisies : " + etablissement.getNotes().size());

        long sansNote = eleves.stream().filter(e -> calculService.moyenneGenerale(e).isEmpty()).count();
        lignes.add("Élèves sans aucune note : " + sansNote);

        Optional<Double> moyenneEtab = eleves.stream()
                .map(calculService::moyenneGenerale).flatMap(Optional::stream)
                .mapToDouble(Double::doubleValue).average().stream().boxed().findFirst();
        lignes.add("Moyenne générale de l'établissement : " + Formatage.moyenne(moyenneEtab));

        eleves.stream()
                .filter(e -> calculService.moyenneGenerale(e).isPresent())
                .max(Comparator.comparingDouble(e -> Formatage.arrondir(calculService.moyenneGenerale(e).get())))
                .ifPresent(e -> lignes.add("Meilleure moyenne : " + e.getNomComplet() + " ("
                        + Formatage.moyenne(calculService.moyenneGenerale(e)) + ")"));
        return lignes;
    }

    private long compterClasses(Cycle cycle) {
        return etablissement.getClasses().stream().filter(c -> c.getNiveau().getCycle() == cycle).count();
    }
}
