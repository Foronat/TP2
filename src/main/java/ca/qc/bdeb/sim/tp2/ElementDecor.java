package ca.qc.bdeb.sim.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.Random;


public class ElementDecor extends ObjetDuJeu {
    private static final double LARGEUR = 80;
    private static final double HAUTEUR = 119;
    private static final Random random = new Random();

    // Les 6 images sont chargées une seule fois
    private static final Image[] IMAGES = new Image[6];

    static {
        for (int i = 0; i < IMAGES.length; i++) {
            IMAGES[i] = new Image("decor" + (i + 1) + ".png");
        }
    }

    private final Image image;


    public ElementDecor(double x) {
        super(new Point2D(x, Camera.HAUTEUR_FENETRE - HAUTEUR + 10),
                new Point2D(LARGEUR, HAUTEUR));
        // image au hasard
        image = IMAGES[random.nextInt(IMAGES.length)];
    }

    @Override
    public void draw(GraphicsContext context, Camera camera) {
        dessinerImage(context, camera, image);
    }
}