package fr.nasraoui.ecole.service;

import fr.nasraoui.ecole.model.note.Matiere;
import fr.nasraoui.ecole.model.note.Periode;
import fr.nasraoui.ecole.model.scolaire.ClasseScolaire;
import fr.nasraoui.ecole.model.scolaire.Eleve;
import fr.nasraoui.ecole.model.scolaire.TypeEleve;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Jeu de données de démonstration (année scolaire 2025-2026) : personnel, 4 classes, 14 élèves,
 * 7 matières, des notes sur 2 trimestres. Cas limites inclus :
 * <ul>
 *   <li>Lina GARCIA (TG2) : aucune note, donc moyenne non calculable ;</li>
 *   <li>Sarah COLIN : élève sans classe ;</li>
 *   <li>Arts plastiques : matière sans aucune note ;</li>
 *   <li>Yanis BENALI : un vrai 0/20, qui est une note valide (différent d'une note absente) ;</li>
 *   <li>Noah LAMBERT : élève en situation de handicap ; le trimestre 3 est vide pour tout le monde.</li>
 * </ul>
 */
public final class DonneesDemo {
    private DonneesDemo() {
    }

    public static void charger(PersonneService personnes, ClasseService classes, NoteService notes) {
        // ----- matières (nom, coefficient) -----
        List<Matiere> matieres = new ArrayList<>();
        matieres.add(notes.creerMatiere("Mathématiques", 3));
        matieres.add(notes.creerMatiere("Français", 3));
        matieres.add(notes.creerMatiere("Histoire-Géographie", 2));
        matieres.add(notes.creerMatiere("Anglais", 2));
        matieres.add(notes.creerMatiere("Physique-Chimie", 2));
        matieres.add(notes.creerMatiere("EPS", 1));
        notes.creerMatiere("Arts plastiques"); // aucune note dans cette matière

        // ----- classes : 2 au collège, 2 au lycée -----
        ClasseScolaire c6a = classes.creerClasse("6A", "6e");
        ClasseScolaire c3b = classes.creerClasse("3B", "3eme");
        ClasseScolaire c2 = classes.creerClasse("2NDE1", "Seconde");
        ClasseScolaire tg2 = classes.creerClasse("TG2", "Terminale");

        // ----- personnel -----
        personnes.creerProviseur("Lefèvre", "Catherine");
        personnes.creerPersonnelAdministratif("Marchand", "Hugo", "Secrétariat");
        personnes.creerPersonnelAdministratif("Benoît", "Sophie", "Vie scolaire");
        personnes.creerProfesseur("Haddad", "Karim", "Mathématiques");
        personnes.creerProfesseur("Girard", "Paul", "Anglais");
        personnes.creerProfesseur("Roux", "Nadia", "Histoire-Géographie");
        personnes.creerProfesseurPrincipal("Moreau", "Julie", "Français", "6A");
        personnes.creerProfesseurPrincipal("Bernard", "Thomas", "Mathématiques", "2NDE1");

        // ----- élèves -----
        Eleve emma = eleve(personnes, classes, c6a, "Martin", "Emma", 2014, 3, 12, TypeEleve.DELEGUE, null);
        Eleve lucas = eleve(personnes, classes, c6a, "Petit", "Lucas", 2014, 7, 1, TypeEleve.SUPPLEANT, null);
        Eleve chloe = eleve(personnes, classes, c6a, "Durand", "Chloé", 2014, 11, 23, TypeEleve.ORDINAIRE, null);
        Eleve noah = eleve(personnes, classes, c6a, "Lambert", "Noah", 2014, 5, 9, TypeEleve.ORDINAIRE,
                "Dyslexie : tiers-temps et police adaptée");

        Eleve ines = eleve(personnes, classes, c3b, "Fontaine", "Inès", 2011, 2, 17, TypeEleve.DELEGUE, null);
        Eleve louis = eleve(personnes, classes, c3b, "Mercier", "Louis", 2011, 9, 30, TypeEleve.SUPPLEANT, null);
        Eleve jade = eleve(personnes, classes, c3b, "Rousseau", "Jade", 2011, 12, 4, TypeEleve.ORDINAIRE, null);

        Eleve hugo = eleve(personnes, classes, c2, "Blanc", "Hugo", 2010, 4, 21, TypeEleve.DELEGUE, null);
        Eleve manon = eleve(personnes, classes, c2, "Garnier", "Manon", 2010, 6, 15, TypeEleve.ORDINAIRE, null);
        Eleve yanis = eleve(personnes, classes, c2, "Benali", "Yanis", 2010, 10, 2, TypeEleve.SUPPLEANT, null);

        Eleve camille = eleve(personnes, classes, tg2, "Faure", "Camille", 2008, 1, 28, TypeEleve.DELEGUE, null);
        eleve(personnes, classes, tg2, "Garcia", "Lina", 2008, 8, 14, TypeEleve.ORDINAIRE, null); // sans note
        Eleve maxime = eleve(personnes, classes, tg2, "Roche", "Maxime", 2008, 3, 6, TypeEleve.SUPPLEANT, null);

        // élève sans classe (pour tester l'affectation depuis les menus)
        personnes.creerEleve("Colin", "Sarah", LocalDate.of(2012, 5, 19));

        // ----- notes : ordre des valeurs = Maths, Français, Hist-Géo, Anglais, Phys-Chimie, EPS ; -1 = pas de note -----
        // T1 : "Contrôle 1" (coef 1) et "Devoir surveillé" (coef 2) ; T2 : "Contrôle 2" (coef 1)
        serie(notes, matieres, emma, "Contrôle 1", 1, Periode.TRIMESTRE_1, LocalDate.of(2025, 9, 25), 15.5, 14, 16, 17, 13.5, 18);
        serie(notes, matieres, emma, "Devoir surveillé", 2, Periode.TRIMESTRE_1, LocalDate.of(2025, 11, 12), 14, 13, -1, 15, -1, -1);
        serie(notes, matieres, emma, "Contrôle 2", 1, Periode.TRIMESTRE_2, LocalDate.of(2026, 1, 22), 16, 15, 14.5, 16, -1, 17);

        serie(notes, matieres, lucas, "Contrôle 1", 1, Periode.TRIMESTRE_1, LocalDate.of(2025, 9, 25), 11, 12.5, 10, 13, 9.5, 14);
        serie(notes, matieres, lucas, "Devoir surveillé", 2, Periode.TRIMESTRE_1, LocalDate.of(2025, 11, 12), 10, 11, 12, -1, -1, -1);
        serie(notes, matieres, lucas, "Contrôle 2", 1, Periode.TRIMESTRE_2, LocalDate.of(2026, 1, 22), 12, 10.5, 11, 14, 12, -1);

        serie(notes, matieres, chloe, "Contrôle 1", 1, Periode.TRIMESTRE_1, LocalDate.of(2025, 9, 25), 8, 9.5, 12, 11, 7, 15);
        serie(notes, matieres, chloe, "Devoir surveillé", 2, Periode.TRIMESTRE_1, LocalDate.of(2025, 11, 12), 9, 8.5, -1, 10, -1, -1);
        serie(notes, matieres, chloe, "Contrôle 2", 1, Periode.TRIMESTRE_2, LocalDate.of(2026, 1, 22), 10, 11, 9, 12, 8.5, 13);

        serie(notes, matieres, noah, "Contrôle 1", 1, Periode.TRIMESTRE_1, LocalDate.of(2025, 9, 25), 13, 10, 14, 12, 11, -1);
        serie(notes, matieres, noah, "Devoir surveillé", 2, Periode.TRIMESTRE_1, LocalDate.of(2025, 11, 12), 12.5, 10, -1, -1, -1, -1);
        serie(notes, matieres, noah, "Contrôle 2", 1, Periode.TRIMESTRE_2, LocalDate.of(2026, 1, 22), 14, 11.5, 13, 12, -1, -1);

        serie(notes, matieres, ines, "Contrôle 1", 1, Periode.TRIMESTRE_1, LocalDate.of(2025, 9, 26), 17, 18, 16, 19, 17.5, 16);
        serie(notes, matieres, ines, "Devoir surveillé", 2, Periode.TRIMESTRE_1, LocalDate.of(2025, 11, 13), 18, 17, -1, 16, 16, -1);
        serie(notes, matieres, ines, "Contrôle 2", 1, Periode.TRIMESTRE_2, LocalDate.of(2026, 1, 23), 19, 17, 18, 20, 18, 17);

        serie(notes, matieres, louis, "Contrôle 1", 1, Periode.TRIMESTRE_1, LocalDate.of(2025, 9, 26), 12, 13, 11, 14, 10, 12);
        serie(notes, matieres, louis, "Devoir surveillé", 2, Periode.TRIMESTRE_1, LocalDate.of(2025, 11, 13), 11, 12, -1, 13, -1, -1);
        serie(notes, matieres, louis, "Contrôle 2", 1, Periode.TRIMESTRE_2, LocalDate.of(2026, 1, 23), 13, 12.5, 12, 15, 11, 13);

        serie(notes, matieres, jade, "Contrôle 1", 1, Periode.TRIMESTRE_1, LocalDate.of(2025, 9, 26), 6, 8, 9, 10, 5.5, 11);
        serie(notes, matieres, jade, "Devoir surveillé", 2, Periode.TRIMESTRE_1, LocalDate.of(2025, 11, 13), 7, 6.5, -1, 8, -1, -1);
        serie(notes, matieres, jade, "Contrôle 2", 1, Periode.TRIMESTRE_2, LocalDate.of(2026, 1, 23), 9, 8, 10, 9.5, 7, 12);

        serie(notes, matieres, hugo, "Contrôle 1", 1, Periode.TRIMESTRE_1, LocalDate.of(2025, 9, 29), 14, 12, 13, 15, 16, 10);
        serie(notes, matieres, hugo, "Devoir surveillé", 2, Periode.TRIMESTRE_1, LocalDate.of(2025, 11, 14), 15, 12.5, -1, 14, 15.5, -1);
        serie(notes, matieres, hugo, "Contrôle 2", 1, Periode.TRIMESTRE_2, LocalDate.of(2026, 1, 26), 16, 13, 12, 15, 17, 11);

        serie(notes, matieres, manon, "Contrôle 1", 1, Periode.TRIMESTRE_1, LocalDate.of(2025, 9, 29), 10, 15, 14, 16, 9, 13);
        serie(notes, matieres, manon, "Devoir surveillé", 2, Periode.TRIMESTRE_1, LocalDate.of(2025, 11, 14), 9.5, 16, -1, 15, -1, -1);
        serie(notes, matieres, manon, "Contrôle 2", 1, Periode.TRIMESTRE_2, LocalDate.of(2026, 1, 26), 11, 14.5, 15, 17, 10, 14);

        serie(notes, matieres, yanis, "Contrôle 1", 1, Periode.TRIMESTRE_1, LocalDate.of(2025, 9, 29), 0, 7, 10, 9, 12, 14); // 0 réel
        serie(notes, matieres, yanis, "Devoir surveillé", 2, Periode.TRIMESTRE_1, LocalDate.of(2025, 11, 14), 4, 8, -1, -1, -1, -1);
        serie(notes, matieres, yanis, "Contrôle 2", 1, Periode.TRIMESTRE_2, LocalDate.of(2026, 1, 26), 6, 9, 8, 10, 11, -1);

        serie(notes, matieres, camille, "Contrôle 1", 1, Periode.TRIMESTRE_1, LocalDate.of(2025, 9, 30), 16, 14.5, 15, 18, 15, 17);
        serie(notes, matieres, camille, "Devoir surveillé", 2, Periode.TRIMESTRE_1, LocalDate.of(2025, 11, 17), 15, 16, -1, 17, -1, -1);
        serie(notes, matieres, camille, "Contrôle 2", 1, Periode.TRIMESTRE_2, LocalDate.of(2026, 1, 27), 17, 15, 16, 18, 16, -1);

        serie(notes, matieres, maxime, "Contrôle 1", 1, Periode.TRIMESTRE_1, LocalDate.of(2025, 9, 30), 9, 11, 10, 12, 8, 13);
        serie(notes, matieres, maxime, "Devoir surveillé", 2, Periode.TRIMESTRE_1, LocalDate.of(2025, 11, 17), 10, 9, -1, -1, -1, -1);
        serie(notes, matieres, maxime, "Contrôle 2", 1, Periode.TRIMESTRE_2, LocalDate.of(2026, 1, 27), 11, 10, 10.5, 13, 9, 14);
    }

    private static Eleve eleve(PersonneService personnes, ClasseService classes, ClasseScolaire classe,
                               String nom, String prenom, int annee, int mois, int jour,
                               TypeEleve type, String amenagements) {
        Eleve eleve = personnes.creerEleve(nom, prenom, LocalDate.of(annee, mois, jour), type, amenagements);
        classes.affecter(eleve, classe);
        return eleve;
    }

    /** Saisit une note par matière ; une valeur négative signifie "pas de note dans cette matière". */
    private static void serie(NoteService notes, List<Matiere> matieres, Eleve eleve, String intitule,
                              double coefficient, Periode periode, LocalDate date, double... valeurs) {
        for (int i = 0; i < valeurs.length; i++) {
            if (valeurs[i] >= 0) {
                notes.ajouterNote(eleve, matieres.get(i), periode, intitule, date, valeurs[i], coefficient);
            }
        }
    }
}
