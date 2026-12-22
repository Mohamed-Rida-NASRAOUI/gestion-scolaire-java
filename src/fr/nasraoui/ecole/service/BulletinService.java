package fr.nasraoui.ecole.service;

import fr.nasraoui.ecole.model.Etablissement;
import fr.nasraoui.ecole.model.note.Matiere;
import fr.nasraoui.ecole.model.note.Periode;
import fr.nasraoui.ecole.model.personne.Proviseur;
import fr.nasraoui.ecole.model.scolaire.Eleve;
import fr.nasraoui.ecole.util.Formatage;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

/** Génération du bulletin scolaire (texte destiné à la console). */
public class BulletinService {
    private static final String DOUBLE_LIGNE = "=".repeat(64);
    private static final String LIGNE = "-".repeat(64);

    private final Etablissement etablissement;
    private final NoteService noteService;
    private final CalculService calculService;

    public BulletinService(Etablissement etablissement, NoteService noteService, CalculService calculService) {
        this.etablissement = etablissement;
        this.noteService = noteService;
        this.calculService = calculService;
    }

    public String genererBulletin(Eleve eleve, Periode periode) {
        StringBuilder sb = new StringBuilder();
        sb.append(DOUBLE_LIGNE).append('\n');
        sb.append(" BULLETIN SCOLAIRE - ").append(periode.getLibelle()).append('\n');
        sb.append(" ").append(etablissement.getNom()).append('\n');
        sb.append(DOUBLE_LIGNE).append('\n');
        sb.append(String.format(" Élève       : %s%n", eleve.getNomComplet()));
        sb.append(String.format(" Identifiant : %s%n", eleve.getId()));
        sb.append(String.format(" Classe      : %s%n",
                eleve.getClasse().map(c -> c.getCode() + " (" + c.getNiveau().getLibelle() + ")").orElse("Non affecté(e)")));
        sb.append(String.format(" Période     : %s%n", periode.getLibelle()));
        sb.append(String.format(" Édité le    : %s%n", Formatage.date(LocalDate.now())));
        sb.append(LIGNE).append('\n');
        sb.append(String.format(" %-26s %5s %6s   %s%n", "Matière", "Coef.", "Notes", "Moyenne /20"));
        sb.append(LIGNE).append('\n');

        for (Map.Entry<Matiere, Optional<Double>> e : calculService.moyennesParMatiere(eleve, periode).entrySet()) {
            Matiere matiere = e.getKey();
            int nombreNotes = noteService.notesDe(eleve, matiere, periode).size();
            sb.append(String.format(" %-26s %5s %6d   %s%n", matiere.getNom(),
                    Formatage.nombre(matiere.getCoefficient()), nombreNotes,
                    Formatage.moyenne(e.getValue(), "Aucune note")));
        }
        sb.append(LIGNE).append('\n');

        Optional<Double> generale = calculService.moyenneGenerale(eleve, periode);
        if (generale.isPresent()) {
            double arrondie = Formatage.arrondir(generale.get());
            sb.append(String.format(" Moyenne générale : %s / 20%n", Formatage.nombre(arrondie)));
            calculService.rang(eleve, periode).ifPresent(rang -> sb.append(String.format(
                    " Rang dans la classe : %d / %d%n", rang, eleve.getClasse().get().getEffectif())));
            sb.append(" Appréciation : ").append(Appreciation.pour(arrondie).getTexte()).append('\n');
        } else {
            sb.append(" Moyenne générale : ").append(Formatage.NON_CALCULABLE)
                    .append(" (aucune note sur cette période)\n");
            sb.append(" Appréciation : aucune appréciation possible sans note.\n");
        }
        sb.append(LIGNE).append('\n');
        etablissement.getPersonnes().stream()
                .filter(p -> p instanceof Proviseur).map(p -> (Proviseur) p).findFirst()
                .ifPresent(p -> sb.append(' ').append(p.getSignature()).append('\n'));
        sb.append(DOUBLE_LIGNE);
        return sb.toString();
    }
}
