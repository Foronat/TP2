package ca.qc.bdeb.sim.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.Random;

/**
 * Un hippocampe du trio. Avance vers la droite en oscillant verticalement,
 * chacun avec sa propre amplitude et sa propre période.
 */
public class Hippocampe extends Projectile {
    private static final Random random = new Random();
    private static final Image IMAGE = new Image("hippocampe.png");

    private final double amplitude;  // entre 30 et 60, signe positif ou négatif au hasard
    private final double periode;    // entre 1.0 et 3.0 secondes
    private final double yInitial;   // y du centre de Gontrand au moment du tir
    private double tempsTotal = 0;   // temps écoulé depuis la création du projectile

    public Hippocampe(Point2D centre) {
        super(centre, new Point2D(20, 36));
        velocite = new Point2D(500, 0); // 500 px/s vers la droite

        double signe = random.nextBoolean() ? 1 : -1;
        amplitude = signe * (30 + random.nextDouble() * 30);
        periode = 1.0 + random.nextDouble() * 2.0;
        yInitial = centre.getY();
    }

    /**
     * La physique de base s'occupe du déplacement horizontal.
     * Ensuite on impose la hauteur : y = amplitude * sin(2π t / période) + yInitial
     */
    @Override
    public void update(double deltaTemps) {
        tempsTotal += deltaTemps;
        super.update(deltaTemps);

        double yCentre = amplitude * Math.sin(2 * Math.PI * tempsTotal / periode) + yInitial;
        // La formule donne la hauteur du CENTRE; la position de l'objet est son coin haut-gauche
        position = new Point2D(position.getX(), yCentre - taille.getY() / 2.0);
    }

    @Override
    public void draw(GraphicsContext context, Camera camera) {
        dessinerImage(context, camera, IMAGE);
    }
}