package ca.qc.bdeb.sim.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
le baril que gontrand peut prendre, bouge de haut en bas
 */
public class Baril extends ObjetDuJeu {
    private static final double MOUVEMENT = 3; // vitesse en s du mouvement
    private static final Image IMAGE_FERME = new Image("baril.png");
    private static final Image IMAGE_OUVERT = new Image("baril-ouvert.png");

    private boolean utilise = false;
    // temps du niveau, pas dt
    private double tempsTotal = 0;


    public Baril(double x) {
        super(new Point2D(x, 0), new Point2D(70, 83));
        mettreAJourPosition(); // place le baril à son y de départ
    }

   // calcule du mouvement avec une formule d'oscillation pour pas que ca soit raide
    private void mettreAJourPosition() {
        double amplitude = (Camera.HAUTEUR_FENETRE - taille.getY()) / 2.0;
        double y = amplitude * Math.sin(2 * Math.PI * tempsTotal / MOUVEMENT) + amplitude;
        position = new Point2D(position.getX(), y);
    }

    @Override
    public void update(double deltaTemps) {
        tempsTotal += deltaTemps;
        mettreAJourPosition();
    }


    public void utiliser() {
        utilise = true;
    }

    public boolean estUtilise() {
        return utilise;
    }

    @Override
    public void draw(GraphicsContext context, Camera camera) {
        dessinerImage(context, camera, utilise ? IMAGE_OUVERT : IMAGE_FERME);
    }
}