package ca.qc.bdeb.sim.tp2;

import javafx.geometry.Point2D;

public class Camera {
    public static final double LARGEUR_FENETRE = 900;
    public static final double HAUTEUR_FENETRE = 520;

    private Point2D positionCamera = new Point2D(0, 0);

    //point 2d de la position de l'ecran
    public Point2D coordoEcran(Point2D positionMonde) {
        return positionMonde.subtract(positionCamera);
    }

    /**
    camera suit gontrand
     si gontrand depasse 1/5 de l'ecran elle arrete
     */
    public void update(ObjetDuJeu gontrand, double largeurNiveau) {
        double x = positionCamera.getX();

        //avance avec gontrand
        x = Math.max(x, gontrand.getGauche() - LARGEUR_FENETRE / 5.0);

      // fin du niveau
        x = Math.min(x, largeurNiveau - LARGEUR_FENETRE);

        positionCamera = new Point2D(x, 0);
    }

    // check si un objet se trouve dans l'écran
    public boolean estVisible(ObjetDuJeu objet) {
        return objet.getDroite() > getX()
                && objet.getGauche() < getX() + LARGEUR_FENETRE
                && objet.getBas() > 0
                && objet.getHaut() < HAUTEUR_FENETRE;
    }

    public double getX() {
        return positionCamera.getX();
    }
}