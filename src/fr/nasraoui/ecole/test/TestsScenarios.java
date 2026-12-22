package fr.nasraoui.ecole.test;

import fr.nasraoui.ecole.exception.DonneeInvalideException;
import fr.nasraoui.ecole.exception.GestionScolaireException;
import fr.nasraoui.ecole.exception.RegleGestionException;
import fr.nasraoui.ecole.model.Etablissement;
import fr.nasraoui.ecole.model.note.Matiere;
import fr.nasraoui.ecole.model.note.Periode;
import fr.nasraoui.ecole.model.personne.*;
import fr.nasraoui.ecole.model.scolaire.*;
import fr.nasraoui.ecole.service.Appreciation;
import fr.nasraoui.ecole.service.DonneesDemo;
import fr.nasraoui.ecole.service.ResultatEleve;
import fr.nasraoui.ecole.ui.Console;
import fr.nasraoui.ecole.ui.ContexteApplication;
import fr.nasraoui.ecole.ui.MenuPrincipal;
import fr.nasraoui.ecole.util.Formatage;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

/**
 * Scénarios de test du sujet (sans bibliothèque externe : lancez simplement la méthode main).
 * Chaque scénario part d'un établissement vierge. Code de retour 1 si au moins une vérification échoue.
 */
public class TestsScenarios {
    private static int scenariosReussis = 0;
    private static int scenariosEchoues = 0;
    private static int verificationsReussies = 0;
    private static int verificationsEchouees = 0;
    private static boolean scenarioEnEchec;
    private static PrintStream sortie;

    public static void main(String[] args) {
        sortie = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        sortie.println("TESTS - Gestion d'un établissement scolaire");
        sortie.println("=".repeat(60));

        scenario(1, "Création d'une personne avec des données valides", TestsScenarios::s01);
        scenario(2, "Refus d'une personne avec données manquantes ou invalides", TestsScenarios::s02);
        scenario(3, "Affichage lisible avec toString()", TestsScenarios::s03);
        scenario(4, "Comparaison de deux personnes avec equals()", TestsScenarios::s04);
        scenario(5, "Cohérence de equals() et hashCode()", TestsScenarios::s05);
        scenario(6, "Création d'un élève et d'un membre du personnel", TestsScenarios::s06);
        scenario(7, "Comportement polymorphe des personnes", TestsScenarios::s07);
        scenario(8, "Création d'une classe de collège", TestsScenarios::s08);
        scenario(9, "Création d'une classe de lycée", TestsScenarios::s09);
        scenario(10, "Refus d'un niveau non autorisé", TestsScenarios::s10);
        scenario(11, "Affectation d'un élève à une classe", TestsScenarios::s11);
        scenario(12, "Prévention des affectations en double / multiples", TestsScenarios::s12);
        scenario(13, "Ajout d'une note valide", TestsScenarios::s13);
        scenario(14, "Refus d'une note < 0 ou > 20 (et autres données invalides)", TestsScenarios::s14);
        scenario(15, "Calcul d'une moyenne pondérée", TestsScenarios::s15);
        scenario(16, "Traitement d'un élève ou d'une matière sans note", TestsScenarios::s16);
        scenario(17, "Génération d'un bulletin complet", TestsScenarios::s17);
        scenario(18, "Gestion d'une saisie incorrecte dans les menus", TestsScenarios::s18);
        scenario(19, "Seuils d'appréciation et arrondi (test complémentaire)", TestsScenarios::s19);
        scenario(20, "Données de démonstration conformes au sujet (test complémentaire)", TestsScenarios::s20);
        scenario(21, "Classement avec ex æquo (test complémentaire)", TestsScenarios::s21);
        scenario(22, "Recherche d'une personne (test complémentaire)", TestsScenarios::s22);

        sortie.println("=".repeat(60));
        sortie.println("Scénarios : " + scenariosReussis + " réussis, " + scenariosEchoues + " échoués");
        sortie.println("Vérifications : " + verificationsReussies + " réussies, " + verificationsEchouees + " échouées");
        if (scenariosEchoues > 0 || verificationsEchouees > 0) {
            System.exit(1);
        }
    }

    // ================= mini-framework =================

    private static void scenario(int numero, String titre, Runnable corps) {
        sortie.println();
        sortie.println("Scénario " + numero + " - " + titre);
        scenarioEnEchec = false;
        try {
            corps.run();
        } catch (Throwable t) {
            scenarioEnEchec = true;
            verificationsEchouees++;
            sortie.println("    [KO] exception inattendue : " + t);
        }
        if (scenarioEnEchec) {
            scenariosEchoues++;
            sortie.println("  => ÉCHEC");
        } else {
            scenariosReussis++;
            sortie.println("  => RÉUSSI");
        }
    }

    private static void verifier(String description, boolean condition) {
        if (condition) {
            verificationsReussies++;
            sortie.println("    [OK] " + description);
        } else {
            verificationsEchouees++;
            scenarioEnEchec = true;
            sortie.println("    [KO] " + description);
        }
    }

    private static void refuse(String description, Class<? extends Throwable> attendue, Runnable action) {
        try {
            action.run();
            verifier(description + " (aucune exception levée !)", false);
        } catch (Throwable t) {
            boolean bon = attendue.isInstance(t);
            verifier(description + " -> " + t.getClass().getSimpleName() + " : " + t.getMessage(), bon);
        }
    }

    private static boolean proche(Optional<Double> valeur, double attendu) {
        return valeur.isPresent() && Math.abs(valeur.get() - attendu) < 1e-9;
    }

    private static ContexteApplication nouveau() {
        Console console = new Console(new ByteArrayInputStream(new byte[0]),
                new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));
        return new ContexteApplication(new Etablissement("Établissement de test"), console);
    }

    private static final LocalDate NAISSANCE = LocalDate.of(2012, 4, 10);

    // ================= scénarios =================

    private static void s01() {
        Professeur p = new Professeur("PRO001", "Haddad", "Karim", "Mathématiques");
        verifier("identifiant, nom et prénom conservés", p.getId().equals("PRO001")
                && p.getNom().equals("Haddad") && p.getPrenom().equals("Karim"));
        verifier("nom complet = \"Karim HADDAD\"", p.getNomComplet().equals("Karim HADDAD"));
        ContexteApplication ctx = nouveau();
        Eleve e = ctx.personnes.creerEleve("Martin", "Emma", NAISSANCE);
        verifier("identifiant généré automatiquement : " + e.getId(), e.getId().equals("ELV001"));
        verifier("la personne est enregistrée dans l'établissement", ctx.personnes.trouverParId("ELV001").equals(e));
    }

    private static void s02() {
        refuse("identifiant vide refusé", DonneeInvalideException.class, () -> new Professeur("", "Haddad", "Karim", "Maths"));
        refuse("nom vide refusé", DonneeInvalideException.class, () -> new Professeur("PRO1", "  ", "Karim", "Maths"));
        refuse("nom null refusé", DonneeInvalideException.class, () -> new Professeur("PRO1", null, "Karim", "Maths"));
        refuse("nom avec chiffres (R2D2) refusé", DonneeInvalideException.class, () -> new Professeur("PRO1", "R2D2", "Karim", "Maths"));
        refuse("prénom vide refusé", DonneeInvalideException.class, () -> new Professeur("PRO1", "Haddad", "", "Maths"));
        refuse("identifiant avec espace refusé", DonneeInvalideException.class, () -> new Professeur("PR 1", "Haddad", "Karim", "Maths"));
        refuse("date de naissance dans le futur refusée", DonneeInvalideException.class,
                () -> new Eleve("ELV1", "Martin", "Emma", LocalDate.now().plusDays(1)));
        refuse("élève de 3 ans refusé", DonneeInvalideException.class,
                () -> new Eleve("ELV1", "Martin", "Emma", LocalDate.now().minusYears(3)));
        Eleve e = new Eleve("ELV1", "Martin", "Emma", NAISSANCE);
        refuse("setNom(\"\") refusé", DonneeInvalideException.class, () -> e.setNom(""));
        verifier("l'état de l'objet est protégé : le nom n'a pas changé", e.getNom().equals("Martin"));
    }

    private static void s03() {
        Eleve e = new Eleve("ELV001", "Martin", "Emma", LocalDate.of(2014, 3, 12));
        String t = e.toString();
        verifier("toString élève : " + t, t.contains("Élève [ELV001] Emma MARTIN")
                && t.contains("12/03/2014") && t.contains("sans classe"));
        Professeur p = new Professeur("PRO001", "Haddad", "Karim", "Mathématiques");
        verifier("toString professeur : " + p, p.toString().startsWith("Professeur [PRO001] Karim HADDAD")
                && p.toString().contains("Enseigne : Mathématiques"));
        Eleve h = new Eleve("ELV002", "Lambert", "Noah", NAISSANCE, "Tiers-temps");
        verifier("toString mentionne les aménagements : " + h, h.toString().contains("aménagements : Tiers-temps"));
    }

    private static void s04() {
        Eleve a = new Eleve("ELV001", "Martin", "Emma", NAISSANCE);
        Eleve memeId = new Eleve("elv001", "Autre", "Nom", LocalDate.of(2011, 1, 1));
        Eleve autre = new Eleve("ELV002", "Martin", "Emma", NAISSANCE);
        verifier("même identifiant (casse ignorée) => égales, même si nom/prénom diffèrent", a.equals(memeId));
        verifier("identifiants différents => différentes, même nom et prénom (homonymes)", !a.equals(autre));
        verifier("comparaison avec null => false", !a.equals(null));
        verifier("comparaison avec un autre type => false", !a.equals("ELV001"));
    }

    private static void s05() {
        Eleve a = new Eleve("ELV001", "Martin", "Emma", NAISSANCE);
        Eleve b = new Eleve("ELV001", "Martin", "Emma", NAISSANCE);
        Eleve c = new Eleve("ELV001", "Martin", "Emma", NAISSANCE);
        verifier("réflexivité", a.equals(a));
        verifier("symétrie", a.equals(b) && b.equals(a));
        verifier("transitivité", a.equals(b) && b.equals(c) && a.equals(c));
        verifier("consistance (appels répétés)", a.equals(b) == a.equals(b) && a.equals(b));
        verifier("hashCode identique pour objets égaux", a.hashCode() == b.hashCode());
        DelegueClasse delegue = new DelegueClasse("ELV001", "Martin", "Emma", NAISSANCE);
        verifier("un élève devenu délégué reste la même personne (équivalence dans les deux sens)",
                a.equals(delegue) && delegue.equals(a));
        verifier("HashSet : une seule personne pour le même identifiant", new HashSet<>(List.of(a, delegue)).size() == 1);
    }

    private static void s06() {
        ContexteApplication ctx = nouveau();
        Eleve eleve = ctx.personnes.creerEleve("Martin", "Emma", NAISSANCE);
        ctx.classes.creerClasse("6A", "6e");
        PersonnelAdministratif admin = ctx.personnes.creerPersonnelAdministratif("Marchand", "Hugo", "Secrétariat");
        Professeur prof = ctx.personnes.creerProfesseur("Haddad", "Karim", "Mathématiques");
        ProfesseurPrincipal pp = ctx.personnes.creerProfesseurPrincipal("Moreau", "Julie", "Français", "6A");
        Proviseur proviseur = ctx.personnes.creerProviseur("Lefèvre", "Catherine");
        verifier("élève créé : " + eleve.getId(), eleve.getId().equals("ELV001"));
        verifier("personnel administratif : " + admin.getId(), admin.getId().startsWith("ADM"));
        verifier("professeur : " + prof.getId(), prof.getId().startsWith("PRO"));
        verifier("professeur principal de 6A", pp.getClasseResponsable().equals("6A"));
        verifier("proviseur : " + proviseur.getId(), proviseur.getId().startsWith("PRV"));
        verifier("5 personnes enregistrées", ctx.personnes.toutes().size() == 5);
        refuse("un second proviseur est refusé", RegleGestionException.class, () -> ctx.personnes.creerProviseur("Autre", "Jean"));
        refuse("un second professeur principal pour 6A est refusé", RegleGestionException.class,
                () -> ctx.personnes.creerProfesseurPrincipal("Dupont", "Luc", "Histoire", "6A"));
    }

    private static void s07() {
        ContexteApplication ctx = nouveau();
        ctx.classes.creerClasse("6A", "6e");
        List<Personne> personnes = new ArrayList<>();
        personnes.add(ctx.personnes.creerEleve("Martin", "Emma", NAISSANCE));
        personnes.add(ctx.personnes.creerEleve("Petit", "Lucas", NAISSANCE, TypeEleve.DELEGUE, null));
        personnes.add(ctx.personnes.creerEleve("Durand", "Chloé", NAISSANCE, TypeEleve.SUPPLEANT, null));
        personnes.add(ctx.personnes.creerPersonnelAdministratif("Marchand", "Hugo", "Secrétariat"));
        personnes.add(ctx.personnes.creerProfesseur("Haddad", "Karim", "Mathématiques"));
        personnes.add(ctx.personnes.creerProfesseurPrincipal("Moreau", "Julie", "Français", "6A"));
        personnes.add(ctx.personnes.creerProviseur("Lefèvre", "Catherine"));
        List<String> roles = new ArrayList<>();
        for (Personne p : personnes) { // référence de type Personne, comportement spécifique à chaque classe
            roles.add(p.getRole());
            verifier("toString() polymorphe commence par le rôle : " + p.getRole(), p.toString().startsWith(p.getRole()));
        }
        verifier("7 rôles distincts via getRole()", new HashSet<>(roles).size() == 7);
        Personne pp = personnes.get(5);
        verifier("le professeur principal EST un professeur (instanceof)", pp instanceof Professeur);
        verifier("responsabilités du professeur principal = matière + responsabilité supplémentaire",
                ((MembrePersonnel) pp).getResponsabilites().contains("Enseigne : Français")
                        && ((MembrePersonnel) pp).getResponsabilites().contains("professeur principal de la classe 6A"));
        verifier("un délégué est un élève (instanceof)", personnes.get(1) instanceof Eleve);
    }

    private static void s08() {
        ContexteApplication ctx = nouveau();
        ClasseScolaire c = ctx.classes.creerClasse("6A", "6eme");
        verifier("classe 6A de niveau 6e : " + c, c.getNiveau() == Niveau.SIXIEME);
        verifier("cycle = collège", c.getNiveau().getCycle() == Cycle.COLLEGE);
        verifier("3e acceptée aussi", ctx.classes.creerClasse("3B", Niveau.TROISIEME).getNiveau().getCycle() == Cycle.COLLEGE);
        verifier("la classe est enregistrée", ctx.classes.lister().size() == 2);
    }

    private static void s09() {
        ContexteApplication ctx = nouveau();
        ClasseScolaire c = ctx.classes.creerClasse("TG2", "Terminale");
        verifier("classe TG2 de niveau Terminale : " + c, c.getNiveau() == Niveau.TERMINALE);
        verifier("cycle = lycée", c.getNiveau().getCycle() == Cycle.LYCEE);
        verifier("\"2nde\" reconnu comme Seconde", ctx.classes.creerClasse("2NDE1", "2nde").getNiveau() == Niveau.SECONDE);
    }

    private static void s10() {
        ContexteApplication ctx = nouveau();
        refuse("niveau \"CM2\" refusé", DonneeInvalideException.class, () -> ctx.classes.creerClasse("CM2A", "CM2"));
        refuse("niveau \"Licence 1\" refusé", DonneeInvalideException.class, () -> ctx.classes.creerClasse("L1", "Licence 1"));
        refuse("niveau vide refusé", DonneeInvalideException.class, () -> ctx.classes.creerClasse("X1", ""));
        refuse("niveau null refusé (constructeur)", DonneeInvalideException.class,
                () -> new ClasseScolaire("CLS1", "6A", (Niveau) null));
        verifier("aucune classe n'a été créée", ctx.classes.lister().isEmpty());
        ctx.classes.creerClasse("6A", "6e");
        refuse("code de classe en doublon refusé", RegleGestionException.class, () -> ctx.classes.creerClasse("6a", "5e"));
    }

    private static void s11() {
        ContexteApplication ctx = nouveau();
        ClasseScolaire classe = ctx.classes.creerClasse("6A", "6e");
        Eleve eleve = ctx.personnes.creerEleve("Martin", "Emma", NAISSANCE);
        ctx.classes.affecter(eleve, classe);
        verifier("l'élève figure dans la classe", classe.getEleves().contains(eleve) && classe.getEffectif() == 1);
        verifier("on retrouve la classe de l'élève : 6A", ctx.classes.classeDe(eleve).orElseThrow().equals(classe));
        ClasseScolaire retiree = ctx.classes.retirer(eleve);
        verifier("retrait : la classe est vide et l'élève sans classe", retiree.equals(classe)
                && classe.getEffectif() == 0 && ctx.classes.classeDe(eleve).isEmpty());
        refuse("retirer un élève sans classe est refusé", RegleGestionException.class, () -> ctx.classes.retirer(eleve));
        refuse("retirer d'une classe qui ne le contient pas est refusé", RegleGestionException.class, () -> classe.retirerEleve(eleve));
        ctx.classes.affecter(eleve, classe);
        verifier("ré-affectation possible après un retrait", classe.getEffectif() == 1);
    }

    private static void s12() {
        ContexteApplication ctx = nouveau();
        ClasseScolaire a = ctx.classes.creerClasse("6A", "6e");
        ClasseScolaire b = ctx.classes.creerClasse("6B", "6e");
        Eleve e = ctx.personnes.creerEleve("Martin", "Emma", NAISSANCE);
        ctx.classes.affecter(e, a);
        refuse("même élève, même classe, deux fois => refusé", RegleGestionException.class, () -> ctx.classes.affecter(e, a));
        refuse("élève déjà dans 6A affecté à 6B => refusé", RegleGestionException.class, () -> ctx.classes.affecter(e, b));
        verifier("l'élève n'est toujours que dans 6A (6B vide)", a.getEffectif() == 1 && b.getEffectif() == 0
                && e.getClasse().orElseThrow().equals(a));
        Eleve d1 = ctx.personnes.creerEleve("Petit", "Lucas", NAISSANCE, TypeEleve.DELEGUE, null);
        Eleve d2 = ctx.personnes.creerEleve("Durand", "Chloé", NAISSANCE, TypeEleve.DELEGUE, null);
        ctx.classes.affecter(d1, a);
        refuse("deuxième délégué dans la même classe refusé", RegleGestionException.class, () -> ctx.classes.affecter(d2, a));
        ctx.classes.affecter(d2, b);
        verifier("le deuxième délégué est accepté dans une autre classe", b.getEffectif() == 1);
        ClasseScolaire pleine = ctx.classes.creerClasse("PLEINE", "4e");
        for (int i = 0; i < ClasseScolaire.EFFECTIF_MAX; i++) {
            ctx.classes.affecter(ctx.personnes.creerEleve("Eleve", "Numero", NAISSANCE), pleine);
        }
        Eleve trop = ctx.personnes.creerEleve("Trop", "Plein", NAISSANCE);
        refuse("classe pleine (35 élèves) : 36e élève refusé", RegleGestionException.class, () -> ctx.classes.affecter(trop, pleine));
    }

    private static void s13() {
        ContexteApplication ctx = nouveau();
        Eleve e = ctx.personnes.creerEleve("Martin", "Emma", NAISSANCE);
        Matiere maths = ctx.notes.creerMatiere("Mathématiques", 3);
        ctx.notes.ajouterNote(e, maths, Periode.TRIMESTRE_1, "Contrôle 1", LocalDate.of(2025, 10, 1), 14.5, 2);
        verifier("note enregistrée : " + ctx.notes.notesDe(e).get(0), ctx.notes.notesDe(e).size() == 1
                && ctx.notes.notesDe(e).get(0).getValeur() == 14.5 && ctx.notes.notesDe(e).get(0).getCoefficient() == 2);
        ctx.notes.ajouterNote(e, maths, Periode.TRIMESTRE_1, "Zéro", 0);
        ctx.notes.ajouterNote(e, maths, Periode.TRIMESTRE_1, "Vingt", 20);
        verifier("bornes 0 et 20 acceptées (surcharge sans coefficient => coef 1)", ctx.notes.notesDe(e).size() == 3);
        verifier("filtre par période", ctx.notes.notesDe(e, Periode.TRIMESTRE_2).isEmpty()
                && ctx.notes.notesDe(e, Periode.TRIMESTRE_1).size() == 3);
    }

    private static void s14() {
        ContexteApplication ctx = nouveau();
        Eleve e = ctx.personnes.creerEleve("Martin", "Emma", NAISSANCE);
        Matiere maths = ctx.notes.creerMatiere("Mathématiques", 3);
        Periode t1 = Periode.TRIMESTRE_1;
        refuse("note -0,5 refusée", DonneeInvalideException.class, () -> ctx.notes.ajouterNote(e, maths, t1, "DS", -0.5));
        refuse("note 20,5 refusée", DonneeInvalideException.class, () -> ctx.notes.ajouterNote(e, maths, t1, "DS", 20.5));
        refuse("note NaN refusée", DonneeInvalideException.class, () -> ctx.notes.ajouterNote(e, maths, t1, "DS", Double.NaN));
        refuse("coefficient 0 refusé", DonneeInvalideException.class, () -> ctx.notes.ajouterNote(e, maths, t1, "DS", 10, 0));
        refuse("coefficient négatif refusé", DonneeInvalideException.class, () -> ctx.notes.ajouterNote(e, maths, t1, "DS", 10, -2));
        refuse("intitulé vide refusé", DonneeInvalideException.class, () -> ctx.notes.ajouterNote(e, maths, t1, " ", 10));
        refuse("date future refusée", DonneeInvalideException.class,
                () -> ctx.notes.ajouterNote(e, maths, t1, "DS", LocalDate.now().plusDays(2), 10, 1));
        refuse("matière non enregistrée refusée", GestionScolaireException.class,
                () -> ctx.notes.ajouterNote(e, new Matiere("Latin"), t1, "DS", 10));
        refuse("élève non enregistré refusé", RegleGestionException.class,
                () -> ctx.notes.ajouterNote(new Eleve("ELV999", "Inconnu", "Jean", NAISSANCE), maths, t1, "DS", 10));
        refuse("coefficient de matière 0 refusé", DonneeInvalideException.class, () -> ctx.notes.creerMatiere("Latin", 0));
        verifier("aucune note n'a été enregistrée par les saisies invalides", ctx.etablissement.getNotes().isEmpty());
    }

    private static void s15() {
        ContexteApplication ctx = nouveau();
        Eleve e = ctx.personnes.creerEleve("Martin", "Emma", NAISSANCE);
        Matiere maths = ctx.notes.creerMatiere("Mathématiques", 3);
        Matiere francais = ctx.notes.creerMatiere("Français", 1);
        LocalDate d = LocalDate.of(2025, 10, 1);
        ctx.notes.ajouterNote(e, maths, Periode.TRIMESTRE_1, "C1", d, 10, 1);
        ctx.notes.ajouterNote(e, maths, Periode.TRIMESTRE_1, "DS", d, 16, 2);
        ctx.notes.ajouterNote(e, francais, Periode.TRIMESTRE_1, "Dictée", d, 10, 1);
        verifier("moyenne maths pondérée par les coefficients des notes = (10x1 + 16x2) / 3 = 14", proche(ctx.calculs.moyenneMatiere(e, maths), 14.0));
        verifier("moyenne française = 10", proche(ctx.calculs.moyenneMatiere(e, francais), 10.0));
        verifier("moyenne générale pondérée par les coefficients des matières = (14x3 + 10x1) / 4 = 13", proche(ctx.calculs.moyenneGenerale(e), 13.0));
        ctx.notes.ajouterNote(e, maths, Periode.TRIMESTRE_2, "C2", d, 20, 1);
        verifier("le trimestre 1 n'est pas modifié par une note du trimestre 2", proche(ctx.calculs.moyenneMatiere(e, maths, Periode.TRIMESTRE_1), 14.0));
        verifier("toutes périodes : (10 + 32 + 20) / 4 = 15,5", proche(ctx.calculs.moyenneMatiere(e, maths), 15.5));
        verifier("trimestre 2 : seule une note de maths => moyenne générale = 20", proche(ctx.calculs.moyenneGenerale(e, Periode.TRIMESTRE_2), 20.0));
        Eleve simple = ctx.personnes.creerEleve("Petit", "Lucas", NAISSANCE);
        ctx.notes.ajouterNote(simple, francais, Periode.TRIMESTRE_1, "A", d, 12, 1);
        ctx.notes.ajouterNote(simple, francais, Periode.TRIMESTRE_1, "B", d, 14, 1);
        verifier("moyenne simple (coefficients égaux) de 12 et 14 = 13", proche(ctx.calculs.moyenneMatiere(simple, francais), 13.0));
    }

    private static void s16() {
        ContexteApplication ctx = nouveau();
        ClasseScolaire classe = ctx.classes.creerClasse("6A", "6e");
        Eleve avec = ctx.personnes.creerEleve("Martin", "Emma", NAISSANCE);
        Eleve sans = ctx.personnes.creerEleve("Petit", "Lucas", NAISSANCE);
        Eleve zero = ctx.personnes.creerEleve("Durand", "Chloé", NAISSANCE);
        ctx.classes.affecter(avec, classe);
        ctx.classes.affecter(sans, classe);
        ctx.classes.affecter(zero, classe);
        Matiere maths = ctx.notes.creerMatiere("Mathématiques", 3);
        Matiere francais = ctx.notes.creerMatiere("Français", 3);
        ctx.notes.ajouterNote(avec, maths, Periode.TRIMESTRE_1, "C1", 12);
        ctx.notes.ajouterNote(zero, maths, Periode.TRIMESTRE_1, "C1", 0);
        verifier("élève sans note : moyenne générale absente (Optional.empty), pas 0", ctx.calculs.moyenneGenerale(sans).isEmpty());
        verifier("élève sans note : moyenne de matière absente", ctx.calculs.moyenneMatiere(sans, maths).isEmpty());
        verifier("matière sans note ignorée : la moyenne générale de Emma vaut 12 (pas 6)", proche(ctx.calculs.moyenneGenerale(avec), 12.0));
        verifier("un vrai 0/20 est une moyenne valide (0,0) et non une absence", proche(ctx.calculs.moyenneGenerale(zero), 0.0));
        String bulletin = ctx.bulletins.genererBulletin(sans, Periode.TRIMESTRE_1);
        verifier("bulletin sans note : \"Non calculable\" affiché", bulletin.contains("Non calculable"));
        verifier("bulletin sans note : aucune moyenne '0,00' affichée", !bulletin.contains("0,00"));
        verifier("bulletin : matière sans note => \"Aucune note\"", bulletin.contains("Aucune note"));
        verifier("bulletin avec un vrai zéro affiche bien 0,00", ctx.bulletins.genererBulletin(zero, Periode.TRIMESTRE_1).contains("0,00 / 20"));
        List<ResultatEleve> resultats = ctx.calculs.resultatsClasse(classe, Periode.TRIMESTRE_1);
        verifier("classement : l'élève sans moyenne est placé en dernier, sans rang",
                resultats.get(2).eleve().equals(sans) && resultats.get(2).rang().isEmpty() && resultats.get(2).moyenne().isEmpty());
        verifier("classement : Emma 1re, Chloé 2e", resultats.get(0).rang().orElse(0) == 1 && resultats.get(1).rang().orElse(0) == 2);
        verifier("moyenne de la classe = moyenne des élèves calculables = (12 + 0) / 2 = 6", proche(ctx.calculs.moyenneClasse(classe, Periode.TRIMESTRE_1), 6.0));
        ClasseScolaire vide = ctx.classes.creerClasse("6B", "6e");
        verifier("classe sans élève : moyenne de classe non calculable", ctx.calculs.moyenneClasse(vide, Periode.TRIMESTRE_1).isEmpty());
        verifier("francais jamais noté : moyenne vide", ctx.calculs.moyenneMatiere(avec, francais).isEmpty());
    }

    private static void s17() {
        ContexteApplication ctx = nouveau();
        DonneesDemo.charger(ctx.personnes, ctx.classes, ctx.notes);
        Eleve emma = ctx.personnes.trouverEleve("ELV001");
        String b = ctx.bulletins.genererBulletin(emma, Periode.TRIMESTRE_1);
        sortie.println(b.lines().map(l -> "      | " + l).reduce((x, y) -> x + "\n" + y).orElse(""));
        verifier("nom et prénom", b.contains("Emma MARTIN"));
        verifier("identifiant", b.contains("ELV001"));
        verifier("classe", b.contains("6A (6e)"));
        verifier("période", b.contains("Trimestre 1"));
        verifier("date d'édition", b.contains(Formatage.date(LocalDate.now())));
        verifier("moyenne par matière (maths = (15,5 + 2 x 14) / 3 = 14,50)", b.contains("Mathématiques") && b.contains("14,50"));
        verifier("matière sans note signalée", b.contains("Arts plastiques") && b.contains("Aucune note"));
        verifier("moyenne générale 14,76 / 20", b.contains("Moyenne générale : 14,76 / 20"));
        verifier("rang dans la classe", b.contains("Rang dans la classe : 1 / 4"));
        verifier("appréciation (14,76 => \"Bon trimestre.\")", b.contains("Bon trimestre."));
        verifier("signature du proviseur", b.contains("Le proviseur : Catherine LEFÈVRE"));
        String t3 = ctx.bulletins.genererBulletin(emma, Periode.TRIMESTRE_3);
        verifier("trimestre 3 (aucune note) : moyenne non calculable", t3.contains("Non calculable"));
        Eleve sansClasse = ctx.personnes.trouverEleve("ELV014");
        verifier("élève sans classe : bulletin possible, classe \"Non affecté(e)\"",
                ctx.bulletins.genererBulletin(sansClasse, Periode.TRIMESTRE_1).contains("Non affecté(e)"));
    }

    private static void s18() {
        ContexteApplication ctxBase = nouveau();
        String saisies = String.join("\n",
                "abc",          // menu principal : texte au lieu d'un nombre
                "42",           // menu principal : hors limites
                "3",            // menu Élèves
                "3",            // Ajouter un élève
                "R2D2",         // nom invalide
                "Dupont",
                "",             // prénom vide
                "Léa",
                "31/02/2010",   // date impossible
                "15/05/2010",
                "9",            // rôle hors limites
                "1",
                "",             // pas de handicap
                "0",            // retour au menu principal
                "3", "2",       // Élèves > Consulter... (identifiant demandé)
                "ELV404",       // élève inexistant
                "annuler",      // abandon de l'opération
                "0",
                "8",            // bulletin
                "ELV404",       // inexistant
                "annuler",
                "10") + "\n";   // quitter
        ByteArrayOutputStream capture = new ByteArrayOutputStream();
        Console console = new Console(new ByteArrayInputStream(saisies.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(capture, true, StandardCharsets.UTF_8));
        ContexteApplication ctx = new ContexteApplication(ctxBase.etablissement, console);
        boolean termineProprement = true;
        try {
            new MenuPrincipal(ctx).lancer();
        } catch (Throwable t) {
            termineProprement = false;
            sortie.println("    exception : " + t);
        }
        String sortieMenus = capture.toString(StandardCharsets.UTF_8);
        verifier("le programme ne s'est pas arrêté brutalement (retour normal de lancer())", termineProprement);
        verifier("choix texte refusé avec message", sortieMenus.contains("Choix invalide : entrez un nombre entre 1 et 10."));
        verifier("nom invalide signalé puis ressaisi", sortieMenus.contains("Nom invalide : lettres, espaces, apostrophes et tirets uniquement."));
        verifier("prénom vide signalé puis ressaisi", sortieMenus.contains("Prénom obligatoire"));
        verifier("date impossible signalée puis ressaisie", sortieMenus.contains("utilisez le format JJ/MM/AAAA"));
        verifier("rôle hors limites signalé", sortieMenus.contains("Choix invalide : entrez un nombre entre 1 et 3."));
        verifier("après corrections, l'élève est créé : Léa DUPONT", ctx.personnes.rechercher("Dupont").size() == 1);
        verifier("élève inexistant signalé clairement", sortieMenus.contains("Aucune personne avec l'identifiant \"ELV404\""));
        verifier("\"annuler\" abandonne l'opération sans erreur", sortieMenus.contains("Opération annulée."));
        verifier("aucun message d'erreur inattendu", !sortieMenus.contains("Erreur inattendue"));
        sortie.println("    (extrait de la sortie console)");
        sortieMenus.lines().filter(l -> l.contains("[Erreur]") || l.contains("[OK]") || l.contains("annulée"))
                .forEach(l -> sortie.println("      | " + l));
        // fin de flux : fermeture propre
        Console vide = new Console(new ByteArrayInputStream(new byte[0]), new PrintStream(new ByteArrayOutputStream()));
        try {
            new MenuPrincipal(new ContexteApplication(new Etablissement("X"), vide)).lancer();
            verifier("fin de flux d'entrée : exception dédiée attendue", false);
        } catch (fr.nasraoui.ecole.exception.FinDeSaisieException e) {
            verifier("fin de flux d'entrée (Ctrl+D) : FinDeSaisieException gérée par Main (fermeture propre)", true);
        }
    }

    private static void s19() {
        verifier("18 => Excellent", Appreciation.pour(18) == Appreciation.EXCELLENT);
        verifier("17,99 => Très bien", Appreciation.pour(17.99) == Appreciation.TRES_BIEN);
        verifier("16 => Très bien", Appreciation.pour(16) == Appreciation.TRES_BIEN);
        verifier("14 => Bien", Appreciation.pour(14) == Appreciation.BIEN);
        verifier("12 => Assez bien", Appreciation.pour(12) == Appreciation.ASSEZ_BIEN);
        verifier("10 => Passable", Appreciation.pour(10) == Appreciation.PASSABLE);
        verifier("8 => Fragile", Appreciation.pour(8) == Appreciation.FRAGILE);
        verifier("7,99 => Insuffisant", Appreciation.pour(7.99) == Appreciation.INSUFFISANT);
        verifier("0 => Insuffisant (note réelle de zéro)", Appreciation.pour(0) == Appreciation.INSUFFISANT);
        verifier("arrondi 2 décimales : 11,996 => 12,00 => Assez bien (cohérent avec l'affichage)",
                Formatage.nombre(11.996).equals("12,00") && Appreciation.pour(Formatage.arrondir(11.996)) == Appreciation.ASSEZ_BIEN);
        verifier("arrondi : 9,994 => 9,99 => Fragile", Formatage.nombre(9.994).equals("9,99") && Appreciation.pour(Formatage.arrondir(9.994)) == Appreciation.FRAGILE);
        verifier("affichage d'une moyenne absente : \"Non calculable\"", Formatage.moyenne(Optional.empty()).equals("Non calculable"));
    }

    private static void s20() {
        ContexteApplication ctx = nouveau();
        DonneesDemo.charger(ctx.personnes, ctx.classes, ctx.notes);
        List<Eleve> eleves = ctx.personnes.eleves();
        verifier("au moins 10 élèves : " + eleves.size(), eleves.size() >= 10);
        verifier("au moins 3 classes : " + ctx.classes.lister().size(), ctx.classes.lister().size() >= 3);
        verifier("classes de collège ET de lycée", ctx.classes.lister().stream().anyMatch(c -> c.getNiveau().getCycle() == Cycle.COLLEGE)
                && ctx.classes.lister().stream().anyMatch(c -> c.getNiveau().getCycle() == Cycle.LYCEE));
        verifier("élève ordinaire, délégué et suppléant présents", eleves.stream().anyMatch(e -> e.getClass() == Eleve.class)
                && eleves.stream().anyMatch(e -> e instanceof DelegueClasse) && eleves.stream().anyMatch(e -> e instanceof DelegueSuppleant));
        verifier("au moins un élève en situation de handicap", eleves.stream().anyMatch(Eleve::isEnSituationDeHandicap));
        List<MembrePersonnel> staff = ctx.personnes.personnel();
        verifier("personnel : administratif, professeur, professeur principal, proviseur",
                staff.stream().anyMatch(p -> p instanceof PersonnelAdministratif)
                        && staff.stream().anyMatch(p -> p.getClass() == Professeur.class)
                        && staff.stream().anyMatch(p -> p instanceof ProfesseurPrincipal)
                        && staff.stream().anyMatch(p -> p instanceof Proviseur));
        verifier("plusieurs matières : " + ctx.notes.matieres().size(), ctx.notes.matieres().size() > 1);
        verifier("plusieurs notes : " + ctx.etablissement.getNotes().size(), ctx.etablissement.getNotes().size() > 1);
        verifier("au moins un élève sans note", eleves.stream().anyMatch(e -> ctx.calculs.moyenneGenerale(e).isEmpty()));
        verifier("au moins une matière sans note", ctx.notes.matieres().stream()
                .anyMatch(m -> eleves.stream().allMatch(e -> ctx.notes.notesDe(e, m, null).isEmpty())));
        verifier("un 0/20 réel existe et reste distinct d'une absence de note",
                ctx.etablissement.getNotes().stream().anyMatch(n -> n.getValeur() == 0.0));
        verifier("un élève sans classe existe (pour tester l'affectation)", eleves.stream().anyMatch(e -> e.getClasse().isEmpty()));
        verifier("statistiques calculables", ctx.statistiques.rapport().size() > 5);
    }

    private static void s21() {
        ContexteApplication ctx = nouveau();
        ClasseScolaire classe = ctx.classes.creerClasse("6A", "6e");
        Matiere maths = ctx.notes.creerMatiere("Mathématiques", 3);
        Eleve a = ctx.personnes.creerEleve("Alpha", "Anna", NAISSANCE);
        Eleve b = ctx.personnes.creerEleve("Bravo", "Ben", NAISSANCE);
        Eleve c = ctx.personnes.creerEleve("Charlie", "Cléo", NAISSANCE);
        for (Eleve e : List.of(a, b, c)) {
            ctx.classes.affecter(e, classe);
        }
        ctx.notes.ajouterNote(a, maths, Periode.TRIMESTRE_1, "C1", 15);
        ctx.notes.ajouterNote(b, maths, Periode.TRIMESTRE_1, "C1", 15);
        ctx.notes.ajouterNote(c, maths, Periode.TRIMESTRE_1, "C1", 10);
        List<ResultatEleve> r = ctx.calculs.resultatsClasse(classe, Periode.TRIMESTRE_1);
        verifier("deux élèves à 15 => rangs 1 et 1", r.get(0).rang().orElse(0) == 1 && r.get(1).rang().orElse(0) == 1);
        verifier("l'élève suivant est 3e (classement olympique)", r.get(2).rang().orElse(0) == 3);
    }

    private static void s22() {
        ContexteApplication ctx = nouveau();
        DonneesDemo.charger(ctx.personnes, ctx.classes, ctx.notes);
        verifier("recherche par prénom (casse ignorée) : \"emma\"", ctx.personnes.rechercher("emma").size() == 1);
        verifier("recherche sans accent : \"chloe\" trouve Chloé", ctx.personnes.rechercher("chloe").size() == 1);
        verifier("recherche par identifiant : \"elv005\"", ctx.personnes.rechercher("elv005").get(0).getNom().equals("Fontaine"));
        verifier("recherche par nom : \"garcia\"", ctx.personnes.rechercher("garcia").size() == 1);
        verifier("recherche sans résultat => liste vide", ctx.personnes.rechercher("zzzz").isEmpty());
        refuse("trouverEleve sur un professeur refusé", GestionScolaireException.class, () -> ctx.personnes.trouverEleve("PRO001"));
    }
}
