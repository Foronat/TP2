package ca.qc.bdeb.sim.tp2;

import javafx.geometry.Point2D;

public abstract class Projectile extends ObjetDuJeu {

    public Projectile(Point2D centre, Point2D taille) {
        // position = coin haut-gauche = centre - taille/2
        super(centre.subtract(taille.multiply(1 / 2.0)), taille);
    }

    public boolean estSorti(Camera camera) {
        return !camera.estVisible(this);
    }
}