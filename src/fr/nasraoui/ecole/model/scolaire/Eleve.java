package fr.nasraoui.ecole.model.scolaire;

import fr.nasraoui.ecole.model.personne.Personne;
import fr.nasraoui.ecole.util.Formatage;
import fr.nasraoui.ecole.util.Validation;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Élève ordinaire (et classe parente des délégués).
 *
 * <p>Le handicap n'est PAS une sous-classe : c'est une caractéristique qui peut se combiner avec
 * n'importe quel rôle (un délégué peut être en situation de handicap). On la représente donc par
 * un attribut (indicateur + description des aménagements), ce qui évite une explosion de classes
 * artificielles comme {@code DelegueHandicape}.</p>
 *
 * <p>La classe de l'élève n'est modifiable que par {@link ClasseScolaire} (même package, setter
 * non public) : les règles d'affectation ne peuvent donc pas être contournées.</p>
 */
public class Eleve extends Personne {
    private final LocalDate dateNaissance;
    private ClasseScolaire classe;
    private boolean enSituationDeHandicap;
    private String amenagements;

    public Eleve(String id, String nom, String prenom, LocalDate dateNaissance) {
        super(id, nom, prenom);
        this.dateNaissance = Validation.dateNaissance(dateNaissance);
    }

    /** Surcharge : élève en situation de handicap, avec la description de ses aménagements. */
    public Eleve(String id, String nom, String prenom, LocalDate dateNaissance, String amenagements) {
        this(id, nom, prenom, dateNaissance);
        declarerHandicap(amenagements);
    }

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public Optional<ClasseScolaire> getClasse() {
        return Optional.ofNullable(classe);
    }

    /** Réservé à {@link ClasseScolaire} (visibilité package). */
    void setClasse(ClasseScolaire classe) {
        this.classe = classe;
    }

    public boolean isEnSituationDeHandicap() {
        return enSituationDeHandicap;
    }

    public String getAmenagements() {
        return amenagements;
    }

    public void declarerHandicap(String amenagements) {
        this.amenagements = Validation.texteObligatoire(amenagements, "Aménagements", 100);
        this.enSituationDeHandicap = true;
    }

    public void retirerHandicap() {
        this.enSituationDeHandicap = false;
        this.amenagements = null;
    }

    @Override
    public String getRole() {
        return "Élève";
    }

    @Override
    public String toString() {
        return super.toString()
                + " - né(e) le " + Formatage.date(dateNaissance)
                + " - " + (classe == null ? "sans classe" : "classe " + classe.getCode())
                + (enSituationDeHandicap ? " - aménagements : " + amenagements : "");
    }
}
