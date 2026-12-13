package fr.univartois.butinfo.ihm.controller;

import java.util.HashMap;
import java.util.Map;

import fr.univartois.butinfo.ihm.model.AbstractCharacter;
import fr.univartois.butinfo.ihm.model.Ghost;
import fr.univartois.butinfo.ihm.model.GameMap;
import fr.univartois.butinfo.ihm.model.PacManControl;
import fr.univartois.butinfo.ihm.model.Tile;
import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;

/**
 * Le contrôleur de la vue : il affiche la carte et les personnages, et
 * transmet le clavier à la façade. Aucune règle du jeu ici.
 */
public class PacManController implements IPacManController {

    /** La taille (en pixels) d'une case, c'est celle des images. */
    private static final int TILE_SIZE = 16;

    @FXML
    private GridPane map;

    @FXML
    private Label scoreLabel;

    @FXML
    private Label vieLabel;

    @FXML
    private Label messageLabel;

    private PacManControl controls;

    private GameMap gameMap;

    /** Pour ne pas recharger la même image depuis le disque à chaque fois. */
    private final Map<String, Image> images = new HashMap<>();

    @Override
    public void setControls(PacManControl controls) {
        this.controls = controls;
    }

    @Override
    public void setScene(Scene scene) {
        // un filtre : on récupère les touches avant les boutons (sinon les flèches changent le focus)
        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyboardEvent);
    }

    private void handleKeyboardEvent(KeyEvent event) {
        if (controls != null && controls.handleKeyPress(event.getCode())) {
            event.consume();
        }
    }

    @FXML
    private void onRestart(ActionEvent event) {
        if (controls != null && gameMap != null) {
            controls.start(gameMap.getHeight(), gameMap.getWidth());
        }
    }

    @Override
    public Image loadImage(String name) {
        return images.computeIfAbsent(name,
                n -> new Image(getClass().getResource("/images/" + n + ".png").toExternalForm()));
    }

    @Override
    public void initMap(GameMap gameMap) {
        this.gameMap = gameMap;
        map.getChildren().clear();

        for (int row = 0; row < gameMap.getHeight(); row++) {
            for (int column = 0; column < gameMap.getWidth(); column++) {
                Tile tile = gameMap.get(row, column);

                ImageView view = new ImageView();
                view.setFitWidth(TILE_SIZE);
                view.setFitHeight(TILE_SIZE);
                // l'image suit le contenu de la case : quand une gomme est mangée, elle disparait toute seule
                view.imageProperty().bind(Bindings.createObjectBinding(
                        () -> loadImage(tile.getContent().getName()), tile.getContentProperty()));
                map.add(view, column, row);
            }
        }
    }

    @Override
    public void linkPlayerScreen(AbstractCharacter character) {
        ImageView view = new ImageView();
        view.setFitWidth(TILE_SIZE);
        view.setFitHeight(TILE_SIZE);

        if (character instanceof Ghost ghost) {
            // le fantôme change d'image quand il a peur
            view.imageProperty().bind(Bindings.createObjectBinding(
                    () -> loadImage(ghost.isAfraid() ? "afraid" : ghost.getName()), ghost.afraidProperty()));
        } else {
            view.setImage(loadImage(character.getName()));
        }

        // placé en dernier dans la grille, donc dessiné par-dessus les cases
        GridPane.setRowIndex(view, character.getRow());
        GridPane.setColumnIndex(view, character.getColumn());
        map.getChildren().add(view);

        character.rowProperty().addListener((obs, oldValue, newValue) -> GridPane.setRowIndex(view, newValue.intValue()));
        character.columnProperty().addListener((obs, oldValue, newValue) -> GridPane.setColumnIndex(view, newValue.intValue()));
    }

    @Override
    public void updateScore(int score) {
        scoreLabel.setText(String.format("%04d", score));
    }

    @Override
    public void updateLives(int lives) {
        vieLabel.setText(String.valueOf(Math.max(lives, 0)));
    }

    @Override
    public void showMessage(String message) {
        messageLabel.setText(message);
    }

}
