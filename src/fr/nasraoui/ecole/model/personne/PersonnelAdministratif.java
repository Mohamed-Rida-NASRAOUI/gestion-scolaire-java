package fr.nasraoui.ecole.model.personne;

import fr.nasraoui.ecole.util.Validation;

import java.time.LocalDate;

/** Personnel administratif (secrétariat, vie scolaire, intendance...). */
public class PersonnelAdministratif extends MembrePersonnel {
    private final String service;

    public PersonnelAdministratif(String id, String nom, String prenom, String service) {
        super(id, nom, prenom);
        this.service = Validation.texteObligatoire(service, "Service", 50);
    }

    public PersonnelAdministratif(String id, String nom, String prenom, String service, LocalDate dateEmbauche) {
        super(id, nom, prenom, dateEmbauche);
        this.service = Validation.texteObligatoire(service, "Service", 50);
    }

    public String getService() {
        return service;
    }

    @Override
    public String getRole() {
        return "Personnel administratif";
    }

    @Override
    public String getResponsabilites() {
        return "Service : " + service;
    }
}
