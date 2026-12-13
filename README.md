# PacMan (version fusionnée)

Un petit PacMan en JavaFX, réalisé pour le TP d'IHM (BUT informatique, Université d'Artois).
(voir la partie « D'où vient le code »). Il n'est pas parfait, mais on peut y jouer de bout en bout.

## Ce qu'on peut faire

- Se balader dans un labyrinthe qui change à chaque partie (petits murs posés au hasard).
- Manger les petites gommes (+1) pour faire monter le score.
- Manger une grosse gomme (dans les 4 coins, +5) : les fantômes ont peur pendant 6 secondes,
  on peut alors les manger (+20) et ils repartent ailleurs.
- Éviter les 4 fantômes : un contact = une vie en moins (3 vies au départ), puis Pacman
  est reposé loin d'eux.
- Gagner en mangeant toutes les gommes, ou perdre à la dernière vie (« GAME OVER »).
- Relancer une partie avec le bouton **Recommencer**.

## Pour lancer le jeu

Il faut un JDK 21. JavaFX est téléchargé tout seul par Gradle (plugin `org.openjfx.javafxplugin`),
donc il faut juste une connexion internet la première fois.

```bash
./gradlew run          # Linux / macOS
gradlew.bat run        # Windows
```

## Les touches

| Action | Touches |
|---|---|
| Monter | flèche haut ou `Z` |
| Descendre | flèche bas ou `S` |
| Aller à gauche | flèche gauche ou `Q` |
| Aller à droite | flèche droite ou `D` |

## Structure du projet

```
src/main/java/fr/univartois/butinfo/ihm/
├── PacManApplication.java        lance la fenêtre et branche tout ensemble
├── controller/
│   ├── IPacManController.java    ce que la façade peut demander à la vue
│   └── PacManController.java     affichage (carte, personnages, labels) + clavier
└── model/
    ├── PacManControl.java        la façade : toutes les règles du jeu
    ├── GameMap.java, Tile.java, TileContent.java, GameMapFactory.java
    └── AbstractCharacter.java, Player.java, Ghost.java, Gum.java
src/main/resources/
├── images/                       les .png (murs, gommes, Pacman, fantômes)
└── fr/univartois/butinfo/ihm/view/PacManview.fxml    la fenêtre
```

## Le fonctionnement, en gros

Le modèle ne sait rien de JavaFX côté affichage, à part les *propriétés* : chaque case a une
propriété « contenu » et chaque personnage a une ligne et une colonne observables. Le contrôleur
accroche des `ImageView` dessus (bindings et listeners), donc dès que le modèle change
(une gomme mangée, un fantôme qui bouge), l'écran suit sans qu'on ait à le redessiner.

Les touches sont attrapées par un filtre sur la scène, passent à `PacManControl`, qui déplace
Pacman, mange la gomme éventuelle et regarde s'il y a une collision. Les fantômes bougent au
hasard toutes les 700 ms grâce à une `Timeline` ; après chacun de leurs pas, on re-vérifie aussi
les collisions.

## D'où vient le code

Le squelette (classes du modèle, licence) vient de **Romain Wallon** (Université d'Artois),
les en-têtes de licence d'origine sont conservés.