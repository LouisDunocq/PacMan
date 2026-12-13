/**
 * Ce logiciel est distribué à des fins éducatives.
 *
 * Il est fourni "tel quel", sans garantie d'aucune sorte, explicite
 * ou implicite, notamment sans garantie de qualité marchande, d'adéquation
 * à un usage particulier et d'absence de contrefaçon.
 * En aucun cas, les auteurs ou titulaires du droit d'auteur ne seront
 * responsables de tout dommage, réclamation ou autre responsabilité, que ce
 * soit dans le cadre d'un contrat, d'un délit ou autre, en provenance de,
 * consécutif à ou en relation avec le logiciel ou son utilisation, ou avec
 * d'autres éléments du logiciel.
 *
 * (c) 2022-2026 Romain Wallon - Université d'Artois.
 * Tous droits réservés.
 */
package fr.univartois.butinfo.ihm.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import fr.univartois.butinfo.ihm.controller.IPacManController;
import javafx.animation.PauseTransition;
import javafx.scene.input.KeyCode;
import javafx.util.Duration;

/**
 * Facade de PacMan : c'est elle qui connait toute la partie (carte, joueur, fantômes)
 * et qui applique les règles. La vue ne fait qu'afficher ce qu'elle lui dit.
 */
public class PacManControl {

    /** Le nombre de fantômes dans une partie. */
    private static final int NB_GHOSTS = 4;

    /** Les couleurs des fantômes (ça correspond aux images). */
    private static final String[] GHOST_COLORS = {"red", "pink", "orange", "blue"};

    /** Distance minimale (en cases) entre Pacman et un fantôme quand on les place. */
    private static final int SAFE_DISTANCE = 6;

    /** Combien de secondes les fantômes ont peur après une grosse gomme. */
    private static final int AFRAID_SECONDS = 6;

    private static final int SCORE_GUM = 1;
    private static final int SCORE_MEGAGUM = 5;
    private static final int SCORE_GHOST = 20;

    private final Random random = new Random();

    private final List<Ghost> ghosts = new ArrayList<>();

    private IPacManController controller;

    private GameMap gameMap;

    private Player player;

    private PauseTransition afraidTimer;

    private int score;

    private int gumsLeft;

    private boolean gameOver;

    /**
     * Lie la façade à la vue (le contrôleur JavaFX).
     *
     * @param controller Le contrôleur de la vue.
     */
    public void setController(IPacManController controller) {
        this.controller = controller;
    }

    /**
     * Démarre une nouvelle partie (ou redémarre, c'est pareil).
     *
     * @param height La hauteur de la carte.
     * @param width La largeur de la carte.
     */
    public void start(int height, int width) {
        stopEverything();
        ghosts.clear();
        score = 0;
        gameOver = false;

        gameMap = GameMapFactory.createMapWithRandomWalls(height, width);
        gumsLeft = countGums();
        controller.initMap(gameMap);

        player = new Player(this);
        placeFarFrom(player, new ArrayList<AbstractCharacter>());
        controller.linkPlayerScreen(player);
        // si Pacman apparait sur une gomme, on la mange direct
        collectGum(gameMap.get(player.getRow(), player.getColumn()));

        for (int i = 0; i < NB_GHOSTS; i++) {
            Ghost ghost = new Ghost(GHOST_COLORS[i % GHOST_COLORS.length], this);
            placeFarFrom(ghost, Collections.singletonList(player));
            ghosts.add(ghost);
            controller.linkPlayerScreen(ghost);
            ghost.animate();
        }

        controller.updateScore(score);
        controller.updateLives(player.getHealth());
        controller.showMessage("");
    }

    /* ------------------------------------------------------------------ */
    /*  Clavier                                                           */
    /* ------------------------------------------------------------------ */

    /**
     * Traduit une touche du clavier en déplacement du joueur.
     * Flèches ou ZQSD (clavier azerty), au choix.
     *
     * @param code La touche pressée.
     *
     * @return true si la touche sert au jeu (donc la vue peut la consommer).
     */
    public boolean handleKeyPress(KeyCode code) {
        switch (code) {
            case UP, Z -> movePlayerUp();
            case DOWN, S -> movePlayerDown();
            case LEFT, Q -> movePlayerLeft();
            case RIGHT, D -> movePlayerRight();
            default -> {
                return false;
            }
        }
        return true;
    }

    public void movePlayerUp() {
        moveUp(player);
    }

    public void movePlayerDown() {
        moveDown(player);
    }

    public void movePlayerLeft() {
        moveLeft(player);
    }

    public void movePlayerRight() {
        moveRight(player);
    }

    /* ------------------------------------------------------------------ */
    /*  Déplacements (utilisés par le joueur ET par les fantômes)         */
    /* ------------------------------------------------------------------ */

    public void moveUp(AbstractCharacter character) {
        move(character, character.getRow() - 1, character.getColumn());
    }

    public void moveDown(AbstractCharacter character) {
        move(character, character.getRow() + 1, character.getColumn());
    }

    public void moveLeft(AbstractCharacter character) {
        move(character, character.getRow(), character.getColumn() - 1);
    }

    public void moveRight(AbstractCharacter character) {
        move(character, character.getRow(), character.getColumn() + 1);
    }

    /**
     * Déplace un personnage sur une case, si c'est possible.
     * Après chaque déplacement on regarde s'il y a une collision : comme ça ça marche
     * aussi quand c'est le fantôme qui vient se coller sur Pacman.
     */
    private void move(AbstractCharacter character, int row, int column) {
        if (gameOver || !gameMap.isOnMap(row, column)) {
            return;
        }
        Tile target = gameMap.get(row, column);
        if (!target.isEmpty()) {
            return;
        }

        character.setPosition(row, column);
        if (character == player) {
            collectGum(target);
        }
        if (!gameOver) {
            checkCollisions();
        }
    }

    /* ------------------------------------------------------------------ */
    /*  Règles du jeu                                                     */
    /* ------------------------------------------------------------------ */

    /**
     * Mange la gomme de la case (s'il y en a une) et met le score à jour.
     */
    private void collectGum(Tile tile) {
        TileContent content = tile.getContent();
        if (!content.hasGum()) {
            return;
        }

        score += (content == TileContent.MEGAGUM) ? SCORE_MEGAGUM : SCORE_GUM;
        tile.setContent(TileContent.PATH);
        gumsLeft--;
        controller.updateScore(score);

        if (content == TileContent.MEGAGUM) {
            scareGhosts();
        }
        if (gumsLeft == 0) {
            endGame("Bravo, plus aucune gomme !");
        }
    }

    /**
     * Regarde si un fantôme est sur la même case que Pacman.
     * Fantôme qui a peur : on le mange. Sinon : on perd une vie.
     */
    private void checkCollisions() {
        for (Ghost ghost : ghosts) {
            if (ghost.getRow() == player.getRow() && ghost.getColumn() == player.getColumn()) {
                if (ghost.isAfraid()) {
                    eatGhost(ghost);
                } else {
                    loseLife();
                }
                return;
            }
        }
    }

    private void eatGhost(Ghost ghost) {
        score += SCORE_GHOST;
        controller.updateScore(score);
        ghost.setAfraid(false);
        // on le renvoie ailleurs, loin du joueur
        placeFarFrom(ghost, Collections.singletonList(player));
    }

    private void loseLife() {
        player.decHealth();
        controller.updateLives(player.getHealth());

        if (player.getHealth() <= 0) {
            endGame("GAME OVER");
            return;
        }
        // il reste des vies : on repose Pacman loin des fantômes et on continue
        placeFarFrom(player, ghosts);
        collectGum(gameMap.get(player.getRow(), player.getColumn()));
    }

    private void scareGhosts() {
        for (Ghost ghost : ghosts) {
            ghost.setAfraid(true);
        }
        if (afraidTimer != null) {
            afraidTimer.stop();
        }
        afraidTimer = new PauseTransition(Duration.seconds(AFRAID_SECONDS));
        afraidTimer.setOnFinished(e -> ghosts.forEach(g -> g.setAfraid(false)));
        afraidTimer.play();
    }

    private void endGame(String message) {
        gameOver = true;
        stopEverything();
        controller.showMessage(message);
    }

    /**
     * Coupe les fantômes et le minuteur de la peur.
     */
    private void stopEverything() {
        for (Ghost ghost : ghosts) {
            ghost.stopAnimation();
        }
        if (afraidTimer != null) {
            afraidTimer.stop();
        }
    }

    /* ------------------------------------------------------------------ */
    /*  Placement des personnages                                         */
    /* ------------------------------------------------------------------ */

    /**
     * Pose un personnage sur une case libre au hasard, en essayant de rester à
     * au moins SAFE_DISTANCE cases des autres. Si ce n'est pas possible
     * (carte trop petite), on prend n'importe quelle case.
     */
    private void placeFarFrom(AbstractCharacter character, List<? extends AbstractCharacter> others) {
        List<Tile> candidates = new ArrayList<>();
        for (Tile tile : gameMap.getEmptyTiles()) {
            boolean farEnough = true;
            for (AbstractCharacter other : others) {
                int distance = Math.abs(tile.getRow() - other.getRow())
                        + Math.abs(tile.getColumn() - other.getColumn());
                if (distance < SAFE_DISTANCE) {
                    farEnough = false;
                    break;
                }
            }
            if (farEnough) {
                candidates.add(tile);
            }
        }
        if (candidates.isEmpty()) {
            candidates = gameMap.getEmptyTiles();
        }

        Tile chosen = candidates.get(random.nextInt(candidates.size()));
        character.setPosition(chosen.getRow(), chosen.getColumn());
    }

    private int countGums() {
        int count = 0;
        for (int row = 0; row < gameMap.getHeight(); row++) {
            for (int column = 0; column < gameMap.getWidth(); column++) {
                if (gameMap.get(row, column).getContent().hasGum()) {
                    count++;
                }
            }
        }
        return count;
    }

    /* ------------------------------------------------------------------ */
    /*  Accesseurs (pratiques pour tester)                                */
    /* ------------------------------------------------------------------ */

    public GameMap getGameMap() {
        return gameMap;
    }

    public Player getPlayer() {
        return player;
    }

    public List<Ghost> getGhosts() {
        return Collections.unmodifiableList(ghosts);
    }

    public int getScore() {
        return score;
    }

    public boolean isGameOver() {
        return gameOver;
    }

}
