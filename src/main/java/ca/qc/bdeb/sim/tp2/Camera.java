package ca.qc.bdeb.sim.tp2;

import javafx.geometry.Point2D;

public class Camera {
    public static final double LARGEUR_FENETRE = 900;
    public static final double HAUTEUR_FENETRE = 520;

    private Point2D positionCamera = new Point2D(0, 0);

    /**
     * Transforme une position du monde en position sur l'écran.
     */
    public Point2D coordoEcran(Point2D positionMonde) {
        return positionMonde.subtract(positionCamera);
    }

    /**
     * Suit Gontrand. La caméra avance quand la gauche de Gontrand dépasse
     * 1/5 de l'écran, ne recule jamais et s'arrête à la fin du niveau.
     */
    public void update(ObjetDuJeu gontrand, double largeurNiveau) {
        double x = positionCamera.getX();

        // Avance pour garder Gontrand à 1/5 de l'écran (jamais de recul)
        x = Math.max(x, gontrand.getGauche() - LARGEUR_FENETRE / 5.0);

        // Ne montre pas plus loin que la fin du niveau
        x = Math.min(x, largeurNiveau - LARGEUR_FENETRE);

        positionCamera = new Point2D(x, 0);
    }

    /**
     * Vrai si l'objet est (au moins en partie) dans l'écran.
     */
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