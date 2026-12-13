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

/**
 * L'énumération TileContent décrit ce qu'une case de la carte peut contenir.
 *
 * Par rapport au squelette, on a rajouté PACGUM et MEGAGUM pour que la carte
 * puisse aussi servir à stocker les gommes (pas besoin de la classe Gum pour ça).
 */
public enum TileContent {

    /** Une case vide, on peut marcher dessus. */
    PATH,

    /** Un mur : personne ne passe. */
    WALL,

    /** Une petite gomme, +1 au score. */
    PACGUM,

    /** Une grosse gomme : elle fait peur aux fantômes pendant quelques secondes. */
    MEGAGUM;

    /**
     * Donne le nom de l'image associée (c'est aussi le nom du fichier .png).
     *
     * @return Le nom de l'image, en minuscules.
     */
    public String getName() {
        return name().toLowerCase();
    }

    /**
     * Dit si on peut marcher sur la case (tout sauf un mur).
     *
     * @return true si ce n'est pas un mur.
     */
    public boolean isEmpty() {
        return this != WALL;
    }

    /**
     * Dit s'il y a une gomme (petite ou grosse) sur la case.
     *
     * @return true pour PACGUM et MEGAGUM.
     */
    public boolean hasGum() {
        return this == PACGUM || this == MEGAGUM;
    }

}
