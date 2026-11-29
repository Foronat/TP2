package ca.qc.bdeb.sim.tp2;

import javafx.geometry.Point2D;

/**
 * Projectile lancé par Gontrand (étoile de mer, hippocampe, boîte de sardines).
 * Classe abstraite : on utilise toujours une sous-classe.
 */
public abstract class Projectile extends ObjetDuJeu {

    /**
     * Crée un projectile dont le CENTRE est à la position donnée
     * (le centre de Gontrand au moment du lancement).
     */
    public Projectile(Point2D centre, Point2D taille) {
        // position = coin haut-gauche = centre - taille/2
        super(centre.subtract(taille.multiply(1 / 2.0)), taille);
    }

    /**
     * Vrai si le projectile est sorti de l'écran et peut être retiré du jeu.
     */
    public boolean estSorti(Camera camera) {
        return !camera.estVisible(this);
    }
}