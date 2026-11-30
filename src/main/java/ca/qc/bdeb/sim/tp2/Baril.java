package ca.qc.bdeb.sim.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
 * Le baril du niveau. Son x est fixe, mais il oscille entre le haut et le bas
 * de l'écran. Quand Gontrand le touche, il change de projectile et le baril
 * est considéré comme utilisé (image ouverte).
 */
public class Baril extends ObjetDuJeu {
    private static final double PERIODE = 3; // secondes pour une oscillation complète
    private static final Image IMAGE_FERME = new Image("baril.png");
    private static final Image IMAGE_OUVERT = new Image("baril-ouvert.png");

    private boolean utilise = false;
    // Temps total écoulé depuis le début du niveau (PAS le deltaTemps)
    private double tempsTotal = 0;

    /**
     * @param x position horizontale, fixée une fois pour toutes au début du niveau
     */
    public Baril(double x) {
        super(new Point2D(x, 0), new Point2D(70, 83));
        mettreAJourPosition(); // place le baril à son y de départ
    }

    /**
     * y = (H - h)/2 * sin(2π t / période) + (H - h)/2
     */
    private void mettreAJourPosition() {
        double amplitude = (Camera.HAUTEUR_FENETRE - taille.getY()) / 2.0;
        double y = amplitude * Math.sin(2 * Math.PI * tempsTotal / PERIODE) + amplitude;
        position = new Point2D(position.getX(), y);
    }

    @Override
    public void update(double deltaTemps) {
        tempsTotal += deltaTemps;
        mettreAJourPosition();
    }

    /** Marque le baril comme déjà utilisé (il change d'image). */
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