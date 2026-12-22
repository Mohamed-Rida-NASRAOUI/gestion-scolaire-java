package fr.nasraoui.ecole.model.scolaire;

import java.time.LocalDate;

/** Délégué de classe : un élève qui représente sa classe (un seul par classe). */
public class DelegueClasse extends Eleve {
    public DelegueClasse(String id, String nom, String prenom, LocalDate dateNaissance) {
        super(id, nom, prenom, dateNaissance);
    }

    public DelegueClasse(String id, String nom, String prenom, LocalDate dateNaissance, String amenagements) {
        super(id, nom, prenom, dateNaissance, amenagements);
    }

    @Override
    public String getRole() {
        return "Délégué de classe";
    }
}
