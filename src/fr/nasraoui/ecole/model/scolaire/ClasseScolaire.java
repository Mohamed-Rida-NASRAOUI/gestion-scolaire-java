package fr.nasraoui.ecole.model.scolaire;

import fr.nasraoui.ecole.exception.DonneeInvalideException;
import fr.nasraoui.ecole.exception.RegleGestionException;
import fr.nasraoui.ecole.util.Validation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Classe scolaire (collège ou lycée). Les règles d'affectation sont contrôlées ICI, dans le modèle,
 * et pas seulement par les menus :
 * <ul>
 *   <li>une classe ne contient que des {@link Eleve} (garanti par le typage de la liste) ;</li>
 *   <li>pas de doublon ; un élève n'est dans qu'une seule classe à la fois ;</li>
 *   <li>un seul délégué et un seul suppléant par classe ; effectif maximal de 35.</li>
 * </ul>
 */
public class ClasseScolaire {
    public static final int EFFECTIF_MAX = 35;

    private final String id;
    private final String code;
    private final Niveau niveau;
    private final List<Eleve> eleves = new ArrayList<>();

    public ClasseScolaire(String id, String code, Niveau niveau) {
        this.id = Validation.identifiant(id);
        this.code = Validation.texteObligatoire(code, "Code de classe", 20);
        if (niveau == null) {
            throw new DonneeInvalideException("Niveau obligatoire.");
        }
        this.niveau = niveau;
    }

    /** Surcharge : le niveau est fourni sous forme de texte ("6eme", "Terminale"...). */
    public ClasseScolaire(String id, String code, String niveauSaisi) {
        this(id, code, Niveau.depuisLibelle(niveauSaisi));
    }

    public String getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public Niveau getNiveau() {
        return niveau;
    }

    public List<Eleve> getEleves() {
        return Collections.unmodifiableList(eleves);
    }

    public int getEffectif() {
        return eleves.size();
    }

    public Optional<Eleve> getDelegue() {
        return eleves.stream().filter(e -> e instanceof DelegueClasse).findFirst();
    }

    public Optional<Eleve> getSuppleant() {
        return eleves.stream().filter(e -> e instanceof DelegueSuppleant).findFirst();
    }

    public void ajouterEleve(Eleve eleve) {
        if (eleve == null) {
            throw new DonneeInvalideException("Élève obligatoire.");
        }
        if (eleves.contains(eleve)) {
            throw new RegleGestionException(eleve.getNomComplet() + " est déjà affecté(e) à la classe " + code + ".");
        }
        if (eleve.getClasse().isPresent()) {
            throw new RegleGestionException(eleve.getNomComplet() + " est déjà affecté(e) à la classe "
                    + eleve.getClasse().get().getCode() + " : retirez-le/la d'abord de cette classe.");
        }
        if (eleves.size() >= EFFECTIF_MAX) {
            throw new RegleGestionException("La classe " + code + " est pleine (" + EFFECTIF_MAX + " élèves maximum).");
        }
        if (eleve instanceof DelegueClasse && getDelegue().isPresent()) {
            throw new RegleGestionException("La classe " + code + " a déjà un délégué : "
                    + getDelegue().get().getNomComplet() + ".");
        }
        if (eleve instanceof DelegueSuppleant && getSuppleant().isPresent()) {
            throw new RegleGestionException("La classe " + code + " a déjà un délégué suppléant : "
                    + getSuppleant().get().getNomComplet() + ".");
        }
        eleves.add(eleve);
        eleve.setClasse(this);
    }

    public void retirerEleve(Eleve eleve) {
        int position = eleves.indexOf(eleve);
        if (position < 0) {
            throw new RegleGestionException("L'élève n'appartient pas à la classe " + code + ".");
        }
        eleves.remove(position).setClasse(null);
    }

    @Override
    public boolean equals(Object autre) {
        return this == autre || (autre instanceof ClasseScolaire && id.equals(((ClasseScolaire) autre).id));
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return code + " (" + niveau.getLibelle() + ", " + niveau.getCycle().getLibelle() + ") - "
                + eleves.size() + " élève(s)";
    }
}
