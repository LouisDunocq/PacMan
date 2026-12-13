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
package fr.univartois.butinfo.ihm;

import fr.univartois.butinfo.ihm.controller.IPacManController;
import fr.univartois.butinfo.ihm.model.PacManControl;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * La classe PacManApplication lance le jeu : elle charge la vue, branche la
 * façade sur le contrôleur et démarre la première partie.
 */
public class PacManApplication extends Application {

    /** Nombre de lignes de la carte. */
    private static final int NB_ROWS = 25;

    /** Nombre de colonnes de la carte. */
    private static final int NB_COLUMNS = 21;

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("view/PacManview.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("PacMan");
        stage.setResizable(false);

        // le câblage dans les deux sens : la vue connait la façade, la façade connait la vue
        IPacManController controller = loader.getController();
        PacManControl controls = new PacManControl();
        controller.setScene(scene);
        controller.setControls(controls);
        controls.setController(controller);

        stage.show();
        controls.start(NB_ROWS, NB_COLUMNS);
    }

    public static void main(String[] args) {
        launch(args);
    }

}
