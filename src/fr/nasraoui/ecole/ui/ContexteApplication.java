package fr.nasraoui.ecole.ui;

import fr.nasraoui.ecole.model.Etablissement;
import fr.nasraoui.ecole.service.*;

/** Regroupe l'établissement, les services et la console pour les passer facilement aux menus. */
public class ContexteApplication {
    public final Etablissement etablissement;
    public final PersonneService personnes;
    public final ClasseService classes;
    public final NoteService notes;
    public final CalculService calculs;
    public final BulletinService bulletins;
    public final StatistiquesService statistiques;
    public final Console console;

    public ContexteApplication(Etablissement etablissement, Console console) {
        this.etablissement = etablissement;
        this.console = console;
        this.personnes = new PersonneService(etablissement);
        this.classes = new ClasseService(etablissement);
        this.notes = new NoteService(etablissement);
        this.calculs = new CalculService(etablissement, notes);
        this.bulletins = new BulletinService(etablissement, notes, calculs);
        this.statistiques = new StatistiquesService(etablissement, personnes, calculs);
    }
}
