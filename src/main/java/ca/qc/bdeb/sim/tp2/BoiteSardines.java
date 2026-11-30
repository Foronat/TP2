package ca.qc.bdeb.sim.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.ArrayList;

/**
sardine de gontrand, sa charge c'est les protons
 */
public class BoiteSardines extends Projectile {
    private static final Image IMAGE = new Image("sardines.png");
    private static final double CHARGE = 900;
    private static final double MASSE = 1;
    private static final double VITESSE_MAX = 400; // px/s

    // reference la liste du niveau des poissons enemies
    private final ArrayList<PoissonEnnemi> poissons;

    public BoiteSardines(Point2D centre, ArrayList<PoissonEnnemi> poissons) {
        super(centre, new Point2D(35, 29));
        this.poissons = poissons;
        // La vélocité initiale est zéro par défaut
    }

    /**
     * champ electrique au centre de l'image, il est selon la charge
     */
    @Override
    public void update(double deltaTemps) {
        Point2D champ = ChampElectrique.champElectrique(poissons, getCentre());
        Point2D force = champ.multiply(CHARGE);
        acceleration = force.multiply(1 / MASSE);

        super.update(deltaTemps); // updatePhysique

        // Limite le module de la vélocité
        if (velocite.magnitude() > VITESSE_MAX) {
            velocite = velocite.normalize().multiply(VITESSE_MAX);
        }

        rebondir();
    }

    // calcule du rebond sur le bord de l'ecran
    private void rebondir() {
        if (getHaut() < 0) {
            position = new Point2D(position.getX(), 0);
            velocite = new Point2D(velocite.getX(), Math.abs(velocite.getY()));
        } else if (getBas() > Camera.HAUTEUR_FENETRE) {
            position = new Point2D(position.getX(), Camera.HAUTEUR_FENETRE - taille.getY());
            velocite = new Point2D(velocite.getX(), -Math.abs(velocite.getY()));
        }
    }

    @Override
    public void draw(GraphicsContext context, Camera camera) {
        dessinerImage(context, camera, IMAGE);
    }
}