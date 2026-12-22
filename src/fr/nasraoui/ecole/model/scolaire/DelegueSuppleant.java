package fr.nasraoui.ecole.model.scolaire;

import java.time.LocalDate;

/** Délégué suppléant : remplace le délégué en cas d'absence (un seul par classe). */
public class DelegueSuppleant extends Eleve {
    public DelegueSuppleant(String id, String nom, String prenom, LocalDate dateNaissance) {
        super(id, nom, prenom, dateNaissance);
    }

    public DelegueSuppleant(String id, String nom, String prenom, LocalDate dateNaissance, String amenagements) {
        super(id, nom, prenom, dateNaissance, amenagements);
    }

    @Override
    public String getRole() {
        return "Délégué suppléant";
    }
}
