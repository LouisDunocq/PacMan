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

import java.util.Random;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.util.Duration;

/**
 * La classe Ghost représente un fantôme : il se balade au hasard tout seul
 * grâce à une Timeline, et il peut avoir peur (quand Pacman mange une grosse gomme).
 */
public class Ghost extends AbstractCharacter {

    /** Le temps (en ms) entre deux déplacements du fantôme. */
    private static final int DELAY_MS = 700;

    /** La couleur du fantôme (c'est aussi le nom de son image). */
    private final String color;

    /** Sert à choisir une direction au hasard. */
    private final Random random = new Random();

    /** L'animation qui fait bouger le fantôme. */
    private Timeline timeline;

    /** Vrai quand le fantôme a peur : la vue change son image en regardant cette propriété. */
    private final BooleanProperty afraid = new SimpleBooleanProperty(false);

    /**
     * Crée un nouveau fantôme.
     *
     * @param color La couleur du fantôme.
     * @param partie La façade de la partie (pour pouvoir se déplacer).
     */
    public Ghost(String color, PacManControl partie) {
        super(Integer.MAX_VALUE, partie);
        this.color = color;
    }

    @Override
    public String getName() {
        return color;
    }

    public BooleanProperty afraidProperty() {
        return afraid;
    }

    public boolean isAfraid() {
        return afraid.get();
    }

    public void setAfraid(boolean value) {
        afraid.set(value);
    }

    /**
     * Essaie de bouger d'une case dans une direction au hasard.
     * Si y'a un mur, tant pis, il ne bouge pas à ce tour-là.
     */
    private void moveRandomly() {
        switch (random.nextInt(4)) {
            case 0 -> partie.moveUp(this);
            case 1 -> partie.moveDown(this);
            case 2 -> partie.moveLeft(this);
            default -> partie.moveRight(this);
        }
    }

    /**
     * Lance le déplacement automatique du fantôme.
     */
    public void animate() {
        stopAnimation();
        timeline = new Timeline(new KeyFrame(Duration.millis(DELAY_MS), e -> moveRandomly()));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();
    }

    /**
     * Arrête le fantôme (fin de partie ou nouvelle partie).
     */
    public void stopAnimation() {
        if (timeline != null) {
            timeline.stop();
        }
    }

}
