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

/**
 * La classe GameMapFactory permet de fabriquer les cartes du jeu.
 * Les noms des méthodes sont ceux du squelette, on a juste ajouté les gommes.
 */
public final class GameMapFactory {

    /** Le générateur aléatoire utilisé pour poser les murs. */
    private static final Random RANDOM = new Random();

    /**
     * On ne veut pas d'instance de cette classe, que des méthodes statiques.
     */
    private GameMapFactory() {
        // rien à faire ici
    }

    /**
     * Crée une carte vide : des murs sur le bord et des petites gommes partout ailleurs.
     *
     * @param height La hauteur de la carte.
     * @param width La largeur de la carte.
     *
     * @return La carte créée.
     */
    public static GameMap createEmptyMap(int height, int width) {
        GameMap map = new GameMap(height, width);

        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                boolean border = (row == 0) || (row == height - 1)
                        || (column == 0) || (column == width - 1);
                map.get(row, column).setContent(border ? TileContent.WALL : TileContent.PACGUM);
            }
        }
        return map;
    }

    /**
     * Crée une carte avec un mur sur une ligne sur deux (sauf aux deux bords,
     * pour laisser passer d'un couloir à l'autre).
     *
     * @param height La hauteur de la carte.
     * @param width La largeur de la carte.
     *
     * @return La carte créée.
     */
    public static GameMap createMapWithRegularIntermediateWall(int height, int width) {
        GameMap map = createEmptyMap(height, width);

        for (int row = 2; row < height - 1; row += 2) {
            for (int column = 2; column < width - 2; column++) {
                map.get(row, column).setContent(TileContent.WALL);
            }
        }
        return map;
    }

    /**
     * Pareil que la méthode d'au-dessus, mais avec un petit mur en plus au hasard
     * dans chaque couloir. Le mur n'est jamais collé au bord : comme ça tous les
     * couloirs restent reliés et on peut toujours manger toutes les gommes.
     * Les 4 coins reçoivent une grosse gomme.
     *
     * @param height La hauteur de la carte.
     * @param width La largeur de la carte.
     *
     * @return La carte créée.
     */
    public static GameMap createMapWithRandomWalls(int height, int width) {
        GameMap map = createMapWithRegularIntermediateWall(height, width);

        for (int row = 3; row < height - 2; row += 2) {
            int column = RANDOM.nextInt(2, width - 2);
            map.get(row, column).setContent(TileContent.WALL);
        }

        // les grosses gommes dans les coins (on vérifie que ce n'est pas un mur, au cas où)
        int[] rows = {1, height - 2};
        int[] columns = {1, width - 2};
        for (int row : rows) {
            for (int column : columns) {
                if (map.get(row, column).getContent() == TileContent.PACGUM) {
                    map.get(row, column).setContent(TileContent.MEGAGUM);
                }
            }
        }
        return map;
    }

}
