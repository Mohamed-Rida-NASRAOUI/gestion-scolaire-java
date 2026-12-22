# Compte rendu de tests

Projet : Gestion d'un établissement scolaire (Java POO). Tests exécutés le 29/10/2026 avec un JDK 21 (compilation `javac`, code cible Java 17+).

## Méthode

Les tests sont automatisés dans `src/fr/nasraoui/ecole/test/TestsScenarios.java` (lanceur sans bibliothèque externe, exécutable par `main`). Chaque scénario repart d'un établissement vierge (sauf ceux qui utilisent volontairement les données de démonstration) et contient plusieurs vérifications : cas normaux, cas d'erreur (exception attendue) et cas limites. Les scénarios 1 à 18 correspondent un par un à la liste du §13 du sujet ; les scénarios 19 à 22 sont complémentaires.

Commande : `java -cp out fr.nasraoui.ecole.test.TestsScenarios` (code de retour 1 si une vérification échoue).

## Résultats

**22 scénarios réussis sur 22 ; 163 vérifications réussies, 0 échouée(s).**

| N° | Scénario | Vérifications réussies | Résultat |
|---|---|---|---|
| 1 | Création d'une personne avec des données valides | 4 | RÉUSSI |
| 2 | Refus d'une personne avec données manquantes ou invalides | 10 | RÉUSSI |
| 3 | Affichage lisible avec toString() | 3 | RÉUSSI |
| 4 | Comparaison de deux personnes avec equals() | 4 | RÉUSSI |
| 5 | Cohérence de equals() et hashCode() | 7 | RÉUSSI |
| 6 | Création d'un élève et d'un membre du personnel | 8 | RÉUSSI |
| 7 | Comportement polymorphe des personnes | 11 | RÉUSSI |
| 8 | Création d'une classe de collège | 4 | RÉUSSI |
| 9 | Création d'une classe de lycée | 3 | RÉUSSI |
| 10 | Refus d'un niveau non autorisé | 6 | RÉUSSI |
| 11 | Affectation d'un élève à une classe | 6 | RÉUSSI |
| 12 | Prévention des affectations en double / multiples | 6 | RÉUSSI |
| 13 | Ajout d'une note valide | 3 | RÉUSSI |
| 14 | Refus d'une note < 0 ou > 20 (et autres données invalides) | 11 | RÉUSSI |
| 15 | Calcul d'une moyenne pondérée | 7 | RÉUSSI |
| 16 | Traitement d'un élève ou d'une matière sans note | 13 | RÉUSSI |
| 17 | Génération d'un bulletin complet | 13 | RÉUSSI |
| 18 | Gestion d'une saisie incorrecte dans les menus | 11 | RÉUSSI |
| 19 | Seuils d'appréciation et arrondi (test complémentaire) | 12 | RÉUSSI |
| 20 | Données de démonstration conformes au sujet (test complémentaire) | 13 | RÉUSSI |
| 21 | Classement avec ex æquo (test complémentaire) | 2 | RÉUSSI |
| 22 | Recherche d'une personne (test complémentaire) | 6 | RÉUSSI |

Signification : à chaque scénario, une ligne `[OK]` est une vérification passée ; une ligne `[KO]` serait un échec. Quand une exception est attendue, le message réellement produit par l'application est affiché dans le journal (ce que verrait l'utilisateur).

## Points d'attention vérifiés

* **Donnée absente ≠ zéro** : un élève sans note est « Non calculable » (scénarios 16, 17) ; une matière sans note est « Aucune note » et n'entre pas dans la moyenne générale ; un vrai `0/20` donne bien `0,00`.
* **Règles métier contrôlées par le modèle**, pas seulement par les menus (scénarios 11, 12) : double affectation, doublon, deuxième délégué, classe pleine.
* **Saisies incorrectes dans les menus** (scénario 18) : choix texte ou hors limites, nom invalide, prénom vide, date impossible (31/02), identifiant inexistant, abandon par `annuler`, fin du flux d'entrée ; le programme ne s'arrête jamais brutalement.
* **equals/hashCode** (scénarios 4, 5) : réflexivité, symétrie, transitivité, consistance, cohérence avec `hashCode`, équivalence élève / délégué de même identifiant.

## Limites des tests

* Les menus sont testés en injectant des saisies prédéfinies dans la console (flux simulé), pas à la main dans IntelliJ.
* Ce sont des tests maison et non du JUnit ; ils sont rejouables à chaque modification.
* Les résultats des scénarios 17 et 20 dépendent des données de démonstration ; les modifier peut obliger à ajuster les valeurs attendues (ex. 14,76).

## Journal d'exécution complet

```text
TESTS - Gestion d'un établissement scolaire
============================================================

Scénario 1 - Création d'une personne avec des données valides
    [OK] identifiant, nom et prénom conservés
    [OK] nom complet = "Karim HADDAD"
    [OK] identifiant généré automatiquement : ELV001
    [OK] la personne est enregistrée dans l'établissement
  => RÉUSSI

Scénario 2 - Refus d'une personne avec données manquantes ou invalides
    [OK] identifiant vide refusé -> DonneeInvalideException : Identifiant obligatoire : la valeur ne peut pas être vide.
    [OK] nom vide refusé -> DonneeInvalideException : Nom obligatoire : la valeur ne peut pas être vide.
    [OK] nom null refusé -> DonneeInvalideException : Nom obligatoire : la valeur ne peut pas être vide.
    [OK] nom avec chiffres (R2D2) refusé -> DonneeInvalideException : Nom invalide : lettres, espaces, apostrophes et tirets uniquement.
    [OK] prénom vide refusé -> DonneeInvalideException : Prénom obligatoire : la valeur ne peut pas être vide.
    [OK] identifiant avec espace refusé -> DonneeInvalideException : Identifiant invalide : lettres, chiffres, '-' et '_' uniquement.
    [OK] date de naissance dans le futur refusée -> DonneeInvalideException : Date de naissance invalide : elle doit être dans le passé.
    [OK] élève de 3 ans refusé -> DonneeInvalideException : Date de naissance invalide : l'âge d'un élève doit être compris entre 5 et 30 ans.
    [OK] setNom("") refusé -> DonneeInvalideException : Nom obligatoire : la valeur ne peut pas être vide.
    [OK] l'état de l'objet est protégé : le nom n'a pas changé
  => RÉUSSI

Scénario 3 - Affichage lisible avec toString()
    [OK] toString élève : Élève [ELV001] Emma MARTIN - né(e) le 12/03/2014 - sans classe
    [OK] toString professeur : Professeur [PRO001] Karim HADDAD - Enseigne : Mathématiques (embauché(e) le 29/10/2026)
    [OK] toString mentionne les aménagements : Élève [ELV002] Noah LAMBERT - né(e) le 10/04/2012 - sans classe - aménagements : Tiers-temps
  => RÉUSSI

Scénario 4 - Comparaison de deux personnes avec equals()
    [OK] même identifiant (casse ignorée) => égales, même si nom/prénom diffèrent
    [OK] identifiants différents => différentes, même nom et prénom (homonymes)
    [OK] comparaison avec null => false
    [OK] comparaison avec un autre type => false
  => RÉUSSI

Scénario 5 - Cohérence de equals() et hashCode()
    [OK] réflexivité
    [OK] symétrie
    [OK] transitivité
    [OK] consistance (appels répétés)
    [OK] hashCode identique pour objets égaux
    [OK] un élève devenu délégué reste la même personne (équivalence dans les deux sens)
    [OK] HashSet : une seule personne pour le même identifiant
  => RÉUSSI

Scénario 6 - Création d'un élève et d'un membre du personnel
    [OK] élève créé : ELV001
    [OK] personnel administratif : ADM001
    [OK] professeur : PRO001
    [OK] professeur principal de 6A
    [OK] proviseur : PRV001
    [OK] 5 personnes enregistrées
    [OK] un second proviseur est refusé -> RegleGestionException : L'établissement a déjà un proviseur.
    [OK] un second professeur principal pour 6A est refusé -> RegleGestionException : La classe 6A a déjà un professeur principal.
  => RÉUSSI

Scénario 7 - Comportement polymorphe des personnes
    [OK] toString() polymorphe commence par le rôle : Élève
    [OK] toString() polymorphe commence par le rôle : Délégué de classe
    [OK] toString() polymorphe commence par le rôle : Délégué suppléant
    [OK] toString() polymorphe commence par le rôle : Personnel administratif
    [OK] toString() polymorphe commence par le rôle : Professeur
    [OK] toString() polymorphe commence par le rôle : Professeur principal
    [OK] toString() polymorphe commence par le rôle : Proviseur
    [OK] 7 rôles distincts via getRole()
    [OK] le professeur principal EST un professeur (instanceof)
    [OK] responsabilités du professeur principal = matière + responsabilité supplémentaire
    [OK] un délégué est un élève (instanceof)
  => RÉUSSI

Scénario 8 - Création d'une classe de collège
    [OK] classe 6A de niveau 6e : 6A (6e, Collège) - 0 élève(s)
    [OK] cycle = collège
    [OK] 3e acceptée aussi
    [OK] la classe est enregistrée
  => RÉUSSI

Scénario 9 - Création d'une classe de lycée
    [OK] classe TG2 de niveau Terminale : TG2 (Terminale, Lycée) - 0 élève(s)
    [OK] cycle = lycée
    [OK] "2nde" reconnu comme Seconde
  => RÉUSSI

Scénario 10 - Refus d'un niveau non autorisé
    [OK] niveau "CM2" refusé -> DonneeInvalideException : Niveau non autorisé : "CM2". Niveaux acceptés (collège et lycée) : 6e, 5e, 4e, 3e, Seconde, Première, Terminale.
    [OK] niveau "Licence 1" refusé -> DonneeInvalideException : Niveau non autorisé : "Licence 1". Niveaux acceptés (collège et lycée) : 6e, 5e, 4e, 3e, Seconde, Première, Terminale.
    [OK] niveau vide refusé -> DonneeInvalideException : Niveau non autorisé : "". Niveaux acceptés (collège et lycée) : 6e, 5e, 4e, 3e, Seconde, Première, Terminale.
    [OK] niveau null refusé (constructeur) -> DonneeInvalideException : Niveau obligatoire.
    [OK] aucune classe n'a été créée
    [OK] code de classe en doublon refusé -> RegleGestionException : Une classe 6A existe déjà.
  => RÉUSSI

Scénario 11 - Affectation d'un élève à une classe
    [OK] l'élève figure dans la classe
    [OK] on retrouve la classe de l'élève : 6A
    [OK] retrait : la classe est vide et l'élève sans classe
    [OK] retirer un élève sans classe est refusé -> RegleGestionException : Emma MARTIN n'est affecté(e) à aucune classe.
    [OK] retirer d'une classe qui ne le contient pas est refusé -> RegleGestionException : L'élève n'appartient pas à la classe 6A.
    [OK] ré-affectation possible après un retrait
  => RÉUSSI

Scénario 12 - Prévention des affectations en double / multiples
    [OK] même élève, même classe, deux fois => refusé -> RegleGestionException : Emma MARTIN est déjà affecté(e) à la classe 6A.
    [OK] élève déjà dans 6A affecté à 6B => refusé -> RegleGestionException : Emma MARTIN est déjà affecté(e) à la classe 6A : retirez-le/la d'abord de cette classe.
    [OK] l'élève n'est toujours que dans 6A (6B vide)
    [OK] deuxième délégué dans la même classe refusé -> RegleGestionException : La classe 6A a déjà un délégué : Lucas PETIT.
    [OK] le deuxième délégué est accepté dans une autre classe
    [OK] classe pleine (35 élèves) : 36e élève refusé -> RegleGestionException : La classe PLEINE est pleine (35 élèves maximum).
  => RÉUSSI

Scénario 13 - Ajout d'une note valide
    [OK] note enregistrée : 01/10/2025 - Mathématiques - Contrôle 1 : 14,50/20 (coef. 2,00, Trimestre 1)
    [OK] bornes 0 et 20 acceptées (surcharge sans coefficient => coef 1)
    [OK] filtre par période
  => RÉUSSI

Scénario 14 - Refus d'une note < 0 ou > 20 (et autres données invalides)
    [OK] note -0,5 refusée -> DonneeInvalideException : Note invalide : elle doit être comprise entre 0 et 20.
    [OK] note 20,5 refusée -> DonneeInvalideException : Note invalide : elle doit être comprise entre 0 et 20.
    [OK] note NaN refusée -> DonneeInvalideException : Note invalide : elle doit être comprise entre 0 et 20.
    [OK] coefficient 0 refusé -> DonneeInvalideException : Coefficient de la note invalide : il doit être strictement positif.
    [OK] coefficient négatif refusé -> DonneeInvalideException : Coefficient de la note invalide : il doit être strictement positif.
    [OK] intitulé vide refusé -> DonneeInvalideException : Intitulé de l'évaluation obligatoire : la valeur ne peut pas être vide.
    [OK] date future refusée -> DonneeInvalideException : Date de l'évaluation invalide : elle ne peut pas être dans le futur.
    [OK] matière non enregistrée refusée -> RegleGestionException : La matière n'est pas enregistrée dans l'établissement.
    [OK] élève non enregistré refusé -> RegleGestionException : L'élève n'est pas enregistré dans l'établissement.
    [OK] coefficient de matière 0 refusé -> DonneeInvalideException : Coefficient de la matière invalide : il doit être strictement positif.
    [OK] aucune note n'a été enregistrée par les saisies invalides
  => RÉUSSI

Scénario 15 - Calcul d'une moyenne pondérée
    [OK] moyenne maths pondérée par les coefficients des notes = (10x1 + 16x2) / 3 = 14
    [OK] moyenne française = 10
    [OK] moyenne générale pondérée par les coefficients des matières = (14x3 + 10x1) / 4 = 13
    [OK] le trimestre 1 n'est pas modifié par une note du trimestre 2
    [OK] toutes périodes : (10 + 32 + 20) / 4 = 15,5
    [OK] trimestre 2 : seule une note de maths => moyenne générale = 20
    [OK] moyenne simple (coefficients égaux) de 12 et 14 = 13
  => RÉUSSI

Scénario 16 - Traitement d'un élève ou d'une matière sans note
    [OK] élève sans note : moyenne générale absente (Optional.empty), pas 0
    [OK] élève sans note : moyenne de matière absente
    [OK] matière sans note ignorée : la moyenne générale de Emma vaut 12 (pas 6)
    [OK] un vrai 0/20 est une moyenne valide (0,0) et non une absence
    [OK] bulletin sans note : "Non calculable" affiché
    [OK] bulletin sans note : aucune moyenne '0,00' affichée
    [OK] bulletin : matière sans note => "Aucune note"
    [OK] bulletin avec un vrai zéro affiche bien 0,00
    [OK] classement : l'élève sans moyenne est placé en dernier, sans rang
    [OK] classement : Emma 1re, Chloé 2e
    [OK] moyenne de la classe = moyenne des élèves calculables = (12 + 0) / 2 = 6
    [OK] classe sans élève : moyenne de classe non calculable
    [OK] francais jamais noté : moyenne vide
  => RÉUSSI

Scénario 17 - Génération d'un bulletin complet
      | ================================================================
      |  BULLETIN SCOLAIRE - Trimestre 1
      |  Établissement de test
      | ================================================================
      |  Élève       : Emma MARTIN
      |  Identifiant : ELV001
      |  Classe      : 6A (6e)
      |  Période     : Trimestre 1
      |  Édité le    : 29/10/2026
      | ----------------------------------------------------------------
      |  Matière                    Coef.  Notes   Moyenne /20
      | ----------------------------------------------------------------
      |  Mathématiques               3,00      2   14,50
      |  Français                    3,00      2   13,33
      |  Histoire-Géographie         2,00      1   16,00
      |  Anglais                     2,00      2   15,67
      |  Physique-Chimie             2,00      1   13,50
      |  EPS                         1,00      1   18,00
      |  Arts plastiques             1,00      0   Aucune note
      | ----------------------------------------------------------------
      |  Moyenne générale : 14,76 / 20
      |  Rang dans la classe : 1 / 4
      |  Appréciation : Bon trimestre.
      | ----------------------------------------------------------------
      |  Le proviseur : Catherine LEFÈVRE
      | ================================================================
    [OK] nom et prénom
    [OK] identifiant
    [OK] classe
    [OK] période
    [OK] date d'édition
    [OK] moyenne par matière (maths = (15,5 + 2 x 14) / 3 = 14,50)
    [OK] matière sans note signalée
    [OK] moyenne générale 14,76 / 20
    [OK] rang dans la classe
    [OK] appréciation (14,76 => "Bon trimestre.")
    [OK] signature du proviseur
    [OK] trimestre 3 (aucune note) : moyenne non calculable
    [OK] élève sans classe : bulletin possible, classe "Non affecté(e)"
  => RÉUSSI

Scénario 18 - Gestion d'une saisie incorrecte dans les menus
    [OK] le programme ne s'est pas arrêté brutalement (retour normal de lancer())
    [OK] choix texte refusé avec message
    [OK] nom invalide signalé puis ressaisi
    [OK] prénom vide signalé puis ressaisi
    [OK] date impossible signalée puis ressaisie
    [OK] rôle hors limites signalé
    [OK] après corrections, l'élève est créé : Léa DUPONT
    [OK] élève inexistant signalé clairement
    [OK] "annuler" abandonne l'opération sans erreur
    [OK] aucun message d'erreur inattendu
    (extrait de la sortie console)
      | Votre choix : [Erreur] Choix invalide : entrez un nombre entre 1 et 10.
      | Votre choix : [Erreur] Choix invalide : entrez un nombre entre 1 et 10.
      | Nom : [Erreur] Nom invalide : lettres, espaces, apostrophes et tirets uniquement. Réessayez (ou tapez 'annuler').
      | Nom : Prénom : [Erreur] Prénom obligatoire : la valeur ne peut pas être vide. Réessayez (ou tapez 'annuler').
      | Prénom : Date de naissance (JJ/MM/AAAA) : [Erreur] Date invalide : utilisez le format JJ/MM/AAAA (exemple : 15/05/2010). Réessayez (ou tapez 'annuler').
      | Rôle (1-3) : [Erreur] Choix invalide : entrez un nombre entre 1 et 3.
      | Rôle (1-3) : Aménagements si situation de handicap (laisser vide sinon) : [OK] Ajouté : Élève [ELV001] Léa DUPONT - né(e) le 15/05/2010 - sans classe
      | Identifiant de l'élève (ex. ELV001) : [Erreur] Aucune personne avec l'identifiant "ELV404". Réessayez (ou tapez 'annuler').
      | Identifiant de l'élève (ex. ELV001) : Opération annulée.
      | Identifiant de l'élève (ex. ELV001) : [Erreur] Aucune personne avec l'identifiant "ELV404". Réessayez (ou tapez 'annuler').
      | Identifiant de l'élève (ex. ELV001) : Opération annulée.
    [OK] fin de flux d'entrée (Ctrl+D) : FinDeSaisieException gérée par Main (fermeture propre)
  => RÉUSSI

Scénario 19 - Seuils d'appréciation et arrondi (test complémentaire)
    [OK] 18 => Excellent
    [OK] 17,99 => Très bien
    [OK] 16 => Très bien
    [OK] 14 => Bien
    [OK] 12 => Assez bien
    [OK] 10 => Passable
    [OK] 8 => Fragile
    [OK] 7,99 => Insuffisant
    [OK] 0 => Insuffisant (note réelle de zéro)
    [OK] arrondi 2 décimales : 11,996 => 12,00 => Assez bien (cohérent avec l'affichage)
    [OK] arrondi : 9,994 => 9,99 => Fragile
    [OK] affichage d'une moyenne absente : "Non calculable"
  => RÉUSSI

Scénario 20 - Données de démonstration conformes au sujet (test complémentaire)
    [OK] au moins 10 élèves : 14
    [OK] au moins 3 classes : 4
    [OK] classes de collège ET de lycée
    [OK] élève ordinaire, délégué et suppléant présents
    [OK] au moins un élève en situation de handicap
    [OK] personnel : administratif, professeur, professeur principal, proviseur
    [OK] plusieurs matières : 7
    [OK] plusieurs notes : 172
    [OK] au moins un élève sans note
    [OK] au moins une matière sans note
    [OK] un 0/20 réel existe et reste distinct d'une absence de note
    [OK] un élève sans classe existe (pour tester l'affectation)
    [OK] statistiques calculables
  => RÉUSSI

Scénario 21 - Classement avec ex æquo (test complémentaire)
    [OK] deux élèves à 15 => rangs 1 et 1
    [OK] l'élève suivant est 3e (classement olympique)
  => RÉUSSI

Scénario 22 - Recherche d'une personne (test complémentaire)
    [OK] recherche par prénom (casse ignorée) : "emma"
    [OK] recherche sans accent : "chloe" trouve Chloé
    [OK] recherche par identifiant : "elv005"
    [OK] recherche par nom : "garcia"
    [OK] recherche sans résultat => liste vide
    [OK] trouverEleve sur un professeur refusé -> ElementIntrouvableException : Karim HADDAD n'est pas un élève (Professeur).
  => RÉUSSI
============================================================
Scénarios : 22 réussis, 0 échoués
Vérifications : 163 réussies, 0 échouées
```
