# Gestion d'un établissement scolaire — Projet Java POO

Application Java **en console** qui gère un établissement scolaire (collège et lycée) : personnes, personnel,
élèves, classes, affectations, notes, moyennes, bulletins et statistiques.
Projet individuel réalisé dans le cadre du TP « Java POO — Gestion d'un établissement scolaire » (ECE).

## 1. Fonctionnalités

| N° du menu | Fonctionnalité |
|---|---|
| 1 | Ajouter, lister et **rechercher** des personnes (nom, prénom ou identifiant, sans tenir compte des accents) |
| 2 | Ajouter et consulter le personnel : administratif, professeur, professeur principal, proviseur |
| 3 | Ajouter et consulter les élèves (ordinaire, délégué, délégué suppléant, situation de handicap) |
| 4 | Créer et afficher les classes, afficher les élèves d'une classe |
| 5 | Affecter un élève à une classe, le **retirer**, consulter la classe d'un élève |
| 6 | Créer des matières, ajouter et consulter les notes (filtre par période) |
| 7 | Moyenne d'un élève par matière, moyenne générale, moyennes et classement d'une classe |
| 8 | Générer le bulletin d'un élève pour un trimestre |
| 9 | Statistiques sur l'établissement + rappel des seuils d'appréciation |
| 10 | Quitter proprement |

Dans tous les sous-menus, `0` permet de revenir au menu précédent. Pendant une saisie, taper `annuler` abandonne
l'opération en cours. Une saisie incorrecte affiche un message clair et la question est reposée : le programme
ne s'arrête jamais brutalement.

Au démarrage, le programme propose de **charger les données de démonstration** (répondre `o`). Lancer avec l'argument
`--demo` charge directement ces données sans poser la question.

**Bonus réalisés** : recherche d'une personne, statistiques supplémentaires, gestion des périodes (trimestres),
rang dans la classe sur le bulletin, tests automatisés (sans bibliothèque externe, voir §7).

## 2. Prérequis

* **JDK 17 ou plus récent** (le code utilise notamment `record`, `Optional.isEmpty()` et `String.repeat`).
* IntelliJ IDEA (Community ou Ultimate). Aucune bibliothèque externe, aucun Maven/Gradle.

## 3. Ouvrir et lancer dans IntelliJ IDEA

1. Décompresser l'archive.
2. `File > Open...` et choisir le dossier du projet (celui qui contient `src/` et `ecole.iml`).
3. Si IntelliJ affiche « Project JDK is not defined » : `File > Project Structure > Project > SDK`, choisir un JDK 17+.
   Si le dossier `src` n'apparaît pas en bleu : clic droit sur `src` > `Mark Directory as` > `Sources Root`.
4. Ouvrir `src/fr/nasraoui/ecole/app/Main.java` et cliquer sur le triangle vert à côté de `main` > `Run 'Main.main()'`.
5. Répondre `o` à « Charger les données de démonstration ? ».

Pour lancer les **tests** : ouvrir `src/fr/nasraoui/ecole/test/TestsScenarios.java` et exécuter sa méthode `main`.

Lancement en ligne de commande (depuis la racine du projet) :

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out fr.nasraoui.ecole.app.Main --demo          # application
java -cp out fr.nasraoui.ecole.test.TestsScenarios      # tests
```

## 4. Organisation des packages

```
src/fr/nasraoui/ecole/
├── app/            Main.java                       point d'entrée
├── model/          Etablissement.java              conteneur : personnes, classes, matières, notes
│   ├── personne/   Personne, MembrePersonnel, PersonnelAdministratif, Professeur,
│   │               ProfesseurPrincipal, Proviseur
│   ├── scolaire/   Eleve, DelegueClasse, DelegueSuppleant, TypeEleve, ClasseScolaire, Niveau, Cycle
│   └── note/       Matiere, Note, Periode
├── service/        PersonneService, ClasseService, NoteService, CalculService, BulletinService,
│                   StatistiquesService, Appreciation, ResultatEleve, DonneesDemo
├── ui/             Console, ContexteApplication, Selecteur, MenuBase, MenuPrincipal + un menu par rubrique
├── exception/      GestionScolaireException et ses sous-classes
├── util/           Validation, Formatage, Texte
└── test/           TestsScenarios.java
```

Séparation des responsabilités : le **modèle** garde ses règles d'intégrité (validation, doublons, affectation),
les **services** portent les traitements (création, calculs, bulletin, statistiques), **ui** ne contient que
l'interaction console, **util** regroupe validations et formatage pour éviter toute duplication.

## 5. Choix de modélisation et règles métier

### 5.1 Hiérarchie des personnes

```
Personne (abstraite)
├── MembrePersonnel (abstraite)
│   ├── PersonnelAdministratif
│   ├── Professeur
│   │   └── ProfesseurPrincipal
│   └── Proviseur
└── Eleve
    ├── DelegueClasse
    └── DelegueSuppleant
```

* `Personne` est **abstraite** : il n'existe pas de « simple personne » dans l'établissement, chacune est un élève ou
  un membre du personnel. « Ajouter une personne » (menu 1) demande donc la catégorie.
* **`ProfesseurPrincipal extends Professeur`** : le sujet dit qu'un professeur principal est un professeur qui assume
  une responsabilité supplémentaire. L'héritage reflète exactement cette relation « est un » ; la matière enseignée
  n'est pas dupliquée et un professeur principal peut être utilisé partout où un professeur est attendu.
* **`Proviseur extends MembrePersonnel`** (et non `Professeur`) : il dirige l'établissement, il n'enseigne pas.
  Il a ses propres attributs (bureau) et méthodes (`getSignature()` utilisée sur les bulletins).
  **`PersonnelAdministratif`** est lui aussi un `MembrePersonnel` avec un attribut propre (service).
* **Délégué de classe / suppléant** étendent `Eleve` : ce sont des élèves avec un rôle supplémentaire. Règle de gestion :
  une classe a au plus un délégué et un suppléant.
* **Handicap = attribut, pas sous-classe** : c'est une caractéristique qui se combine avec n'importe quel rôle
  (un délégué peut être en situation de handicap). Une sous-classe `EleveHandicape` obligerait à créer aussi
  `DelegueHandicape`, `SuppleantHandicape`... : des classes artificielles. `Eleve` porte donc un indicateur
  `enSituationDeHandicap` et la description des `amenagements` (modifiables depuis le menu Élèves).
* La matière d'un professeur et la classe d'un professeur principal sont stockées sous forme de **texte** (nom de la
  matière, code de la classe) pour que le package `personne` ne dépende pas des packages `scolaire` et `note`
  (pas de dépendance circulaire).

### 5.2 Règle d'égalité (`equals`)

**Deux personnes sont égales si et seulement si elles ont le même identifiant** (insensible à la casse).
Justification : l'identifiant est stable et unique, alors que nom et prénom peuvent changer ou être partagés par des
homonymes. De plus, `equals` est écrite dans `Personne` en `final` avec `instanceof Personne` (et non `getClass()`) : un
élève et le même élève devenu `DelegueClasse` restent égaux dans les deux sens (symétrie), et aucune sous-classe ne peut
casser le contrat. `hashCode()` est basé sur le même identifiant (contrat equals/hashCode respecté).
Les matières sont égales si leur nom est le même (casse et accents ignorés) ; les classes si leur identifiant est le même.

### 5.3 Encapsulation et validation

Tous les attributs sont `private`. Les objets sont validés dès la construction (impossible d'obtenir un objet invalide)
et dans les mutateurs (`setNom("")` est refusé et l'ancien nom est conservé). La liste d'élèves d'une classe n'est
exposée qu'en lecture seule (`Collections.unmodifiableList`) et la classe d'un élève n'est modifiable que par
`ClasseScolaire` (setter de visibilité *package*) : **les règles d'affectation ne peuvent pas être contournées**, y compris
par du code qui n'utiliserait pas les menus.

### 5.4 Surcharge, redéfinition, `super`

* **Surcharge** (même nom, signatures différentes, résolue à la compilation) : constructeurs de `Eleve` (avec/sans
  aménagements), `ClasseScolaire` (niveau `Niveau` ou texte), `Matiere`, `Note`, `MembrePersonnel` (date d'embauche
  explicite ou du jour) ; méthodes `NoteService.ajouterNote` (3 variantes), `NoteService.notesDe` (3 variantes),
  `CalculService.moyenneMatiere` / `moyenneGenerale` (avec ou sans période), `PersonneService.creerEleve`,
  `ClasseService.creerClasse`.
* **Redéfinition** (`@Override`, une sous-classe remplace le comportement hérité, résolue à l'exécution selon le type
  réel de l'objet) : `getRole()`, `getResponsabilites()`, `toString()`, `equals()` / `hashCode()` (de `Object`).
  `ProfesseurPrincipal.getResponsabilites()` appelle `super.getResponsabilites()` puis ajoute sa responsabilité ;
  `Eleve.toString()` et `MembrePersonnel.toString()` complètent `super.toString()`. Tous les constructeurs de
  sous-classes appellent `super(...)`.
* **Différence** : la surcharge choisit la méthode selon les *types des paramètres* (compilation) ; la redéfinition choisit
  l'implémentation selon le *type réel de l'objet* (exécution, polymorphisme).

### 5.5 Polymorphisme

Les personnes sont manipulées via des références `Personne` : la liste du menu 1 appelle `toString()`, les statistiques
regroupent par `getRole()`, les bulletins utilisent `Proviseur.getSignature()` retrouvé parmi les `Personne`. Chaque
objet conserve le comportement de sa classe réelle.

### 5.6 Classes et niveaux

Niveaux autorisés (enum `Niveau`, avec son `Cycle`) : 6e, 5e, 4e, 3e (collège), Seconde, Première, Terminale (lycée).
Toute autre saisie (« CM2 », « Licence 1 »...) est refusée avec la liste des niveaux acceptés. Les saisies courantes sont
comprises (« 6eme », « sixième », « 2nde », « tle »...). Règles contrôlées par le modèle :

* un élève n'est dans **qu'une seule classe** à la fois (il faut le retirer avant de le réaffecter) ;
* pas de doublon dans une classe ; une classe ne contient que des `Eleve` (typage de la liste) ;
* un seul délégué et un seul délégué suppléant par classe ; 35 élèves maximum ;
* le code de classe est unique (« 6a » et « 6A » sont le même code) ;
* un seul proviseur dans l'établissement ; un seul professeur principal par classe.

## 6. Règles de calcul des moyennes et appréciations

* **Note** : valeur entre 0 et 20 (bornes comprises), coefficient strictement positif (1 par défaut), intitulé obligatoire,
  date non future, associée à un élève, une matière et un trimestre. Les données sont validées **avant** l'enregistrement.
* **Moyenne d'une matière** = Σ(note × coefficient de la note) / Σ(coefficients des notes). Avec des coefficients égaux,
  c'est la moyenne simple.
* **Moyenne générale** = Σ(moyenne de matière × coefficient de la matière) / Σ(coefficients des matières **qui ont au moins
  une note**).
* **Matière sans note** : ignorée dans la moyenne générale (elle n'est jamais comptée comme 0) ; affichée « Aucune note ».
* **Élève sans aucune note** : pas de moyenne (`Optional.empty()`), affichée « **Non calculable** », jamais 0. Un vrai zéro
  (`0/20`) reste une note valide et donne une moyenne de 0,00.
* **Période** : les calculs se font par trimestre ou toutes périodes confondues.
* **Arrondi** : calculs en pleine précision ; **2 décimales** à l'affichage, arrondi « au plus proche » (`HALF_UP`),
  virgule comme séparateur. L'appréciation et le classement utilisent la moyenne **arrondie**, pour être cohérents avec
  ce qui est affiché.
* **Moyenne d'une classe** = moyenne des moyennes générales *calculables* de ses élèves. **Classement** : du meilleur au
  moins bon, ex æquo au même rang (1, 1, 3), élèves sans moyenne en fin de liste sans rang.
* Tous ces calculs sont **uniquement** dans `CalculService` (aucune duplication).

**Seuils d'appréciation** (moyenne générale arrondie, sur 20) :

| Moyenne | Appréciation |
|---|---|
| ≥ 18 | Excellent trimestre, félicitations. |
| ≥ 16 et < 18 | Très bon trimestre. |
| ≥ 14 et < 16 | Bon trimestre. |
| ≥ 12 et < 14 | Assez bon trimestre, continuez ainsi. |
| ≥ 10 et < 12 | Résultats corrects mais fragiles. |
| ≥ 8 et < 10 | Résultats insuffisants, des efforts sont nécessaires. |
| < 8 | Résultats très insuffisants, un accompagnement est conseillé. |
| non calculable | Aucune appréciation possible sans note. |

Le bulletin affiche : nom, prénom, identifiant, classe, période, date d'édition, moyenne et nombre de notes par matière,
moyenne générale, rang dans la classe, appréciation et signature du proviseur. La situation de handicap n'y figure pas
(donnée sensible).

## 7. Tests

`TestsScenarios` exécute les **18 scénarios du sujet** + 4 scénarios complémentaires (seuils et arrondi, données de
démonstration, ex æquo, recherche), soit plus de 160 vérifications. Il s'agit d'un lanceur sans dépendance : aucun
téléchargement n'est nécessaire pour l'exécuter. Résultats détaillés : **`COMPTE_RENDU_TESTS.md`**.

## 8. Données de démonstration

Établissement « Collège-Lycée des Quinconces » ; personnel : 1 proviseur, 2 administratifs, 3 professeurs,
2 professeurs principaux (6A et 2NDE1) ; classes 6A, 3B (collège), 2NDE1, TG2 (lycée) ; 14 élèves dont 4 délégués,
4 suppléants et 1 élève en situation de handicap ; 7 matières ; 172 notes sur les trimestres 1 et 2.
Cas limites volontaires : **Lina GARCIA** (ELV012) n'a aucune note, **Sarah COLIN** (ELV014) n'a pas de classe,
**Arts plastiques** n'a aucune note, **Yanis BENALI** (ELV010) a un vrai 0/20, le **trimestre 3** est vide pour tous.

Parcours conseillé pour la démonstration : menu 8 → `ELV001` → trimestre 1 (bulletin complet) ; menu 8 → `ELV012`
(« Non calculable ») ; menu 7 → classement de `TG2` ; menu 5 → affecter `ELV014` à `6A`, puis retenter (refus).

## 9. Limites connues

* Les données sont **en mémoire** : elles sont perdues à la fermeture (pas de sauvegarde fichier/base de données).
* Le rôle d'un élève (ordinaire, délégué, suppléant) est choisi à la création ; il n'y a pas de menu pour le changer
  ensuite (il faudrait recréer l'élève). C'est la contrepartie de la modélisation par héritage demandée.
* Pas de suppression de personnes, de classes ou de notes, ni de modification d'une note déjà saisie.
* Les tests sont un lanceur maison, pas du JUnit (téléchargement de JUnit impossible dans l'environnement de
  développement) ; la conversion en JUnit 5 est directe (une méthode `@Test` par scénario).
* Affichage des accents : la console est configurée en UTF-8. Sous Windows, si les accents s'affichent mal en dehors
  d'IntelliJ, lancer `chcp 65001` avant `java`.
* Les fichiers de configuration IntelliJ (`ecole.iml`, `.idea/`) sont écrits à la main et n'ont pas pu être essayés dans
  IntelliJ lors du développement (le code, lui, a été compilé et testé avec un JDK 21). S'il ne s'ouvre pas comme attendu,
  suivre l'étape 3 du §3.
