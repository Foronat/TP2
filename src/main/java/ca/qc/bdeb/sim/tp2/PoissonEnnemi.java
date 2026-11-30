package ca.qc.bdeb.sim.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.Random;

/**
 * Un poisson ennemi. Arrive depuis la droite de l'écran, fonce vers Gontrand
 * en accélérant vers la gauche, avec une petite vitesse verticale au hasard.
 */
public class PoissonEnnemi extends ObjetDuJeu {
    private static final Random random = new Random();

    // Proportions des images originales : 120 px de large pour 104 px de haut
    private static final double RATIO_LARGEUR = 120.0 / 104.0;

    // Les 5 images sont chargées une seule fois
    private static final Image[] IMAGES = new Image[5];

    static {
        for (int i = 0; i < IMAGES.length; i++) {
            IMAGES[i] = new Image("poisson" + (i + 1) + ".png");
        }
    }

    private final Image image;

    /**
     *
     * @param numeroNiveau numéro du niveau (plus il est grand, plus le poisson est rapide)
     * @param xDepart      position x de départ (bord droit de l'écran)
     */
    public PoissonEnnemi(int numeroNiveau, double xDepart) {
        super(new Point2D(xDepart, y()), tailleAleatoire());

        // Image au hasard parmi les 5
        image = IMAGES[random.nextInt(IMAGES.length)];

        // Vitesse horizontale : 100 * niveau^0.33 + 200, vers la gauche
        double vx = -(100 * Math.pow(numeroNiveau, 0.33) + 200);

        // Petite vitesse verticale entre 0 et 100, vers le haut ou le bas au hasard
        double vy = random.nextDouble() * 100;
        if (random.nextBoolean()) {
            vy = -vy;
        }
        velocite = new Point2D(vx, vy);

        // Le poisson fonce vers Gontrand : il accélère vers la gauche
        acceleration = new Point2D(-500, 0);
    }

    /**
     * Position y initiale : entre 1/5 et 4/5 de la hauteur du jeu.
     * Static car appelée dans l'appel à super(), avant que l'objet existe.
     */
    private static double y() {
        double h = Camera.HAUTEUR_FENETRE;
        return h / 5.0 + random.nextDouble() * (h * 3 / 5.0);
    }

    /**
     * Hauteur entre 50 et 120 px, largeur calculée pour garder les proportions.
     */
    private static Point2D tailleAleatoire() {
        double hauteur = 50 + random.nextDouble() * 70;
        return new Point2D(hauteur * RATIO_LARGEUR, hauteur);
    }

    @Override
    public void draw(GraphicsContext context, Camera camera) {
        dessinerImage(context, camera, image);
    }
}