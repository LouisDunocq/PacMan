package fr.univartois.butinfo.ihm.controller;

import fr.univartois.butinfo.ihm.model.AbstractCharacter;
import fr.univartois.butinfo.ihm.model.GameMap;
import fr.univartois.butinfo.ihm.model.PacManControl;
import javafx.scene.Scene;
import javafx.scene.image.Image;

/**
 * Ce que la façade a le droit de demander à la vue.
 * (La façade ne connait que cette interface, pas le vrai contrôleur JavaFX.)
 */
public interface IPacManController {

    /**
     * Donne à la vue la façade du jeu.
     *
     * @param controls La façade.
     */
    void setControls(PacManControl controls);

    /**
     * Donne la scène à la vue, pour qu'elle puisse écouter le clavier.
     *
     * @param scene La scène de l'application.
     */
    void setScene(Scene scene);

    /**
     * Construit l'affichage de la carte (une image par case).
     *
     * @param gameMap La carte à afficher.
     */
    void initMap(GameMap gameMap);

    /**
     * Charge une image du dossier images (sans le .png).
     *
     * @param name Le nom de l'image.
     *
     * @return L'image chargée.
     */
    Image loadImage(String name);

    /**
     * Affiche un personnage et suit ses déplacements.
     *
     * @param character Le personnage (Pacman ou fantôme).
     */
    void linkPlayerScreen(AbstractCharacter character);

    void updateScore(int score);

    void updateLives(int lives);

    /**
     * Affiche un message au milieu (fin de partie...). Une chaine vide l'efface.
     *
     * @param message Le message.
     */
    void showMessage(String message);

}
