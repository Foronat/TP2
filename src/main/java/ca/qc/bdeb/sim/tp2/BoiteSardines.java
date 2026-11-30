package ca.qc.bdeb.sim.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.ArrayList;

/**
 * Boîte de sardines enrichies en protons (charge +900). Elle est attirée
 * par les poissons ennemis (charge -900) grâce au champ électrique.
 */
public class BoiteSardines extends Projectile {
    private static final Image IMAGE = new Image("sardines.png");
    private static final double CHARGE = 900;
    private static final double MASSE = 1;
    private static final double VITESSE_MAX = 400; // px/s

    // Référence vers la liste de poissons du niveau (elle se met à jour toute seule)
    private final ArrayList<PoissonEnnemi> poissons;

    public BoiteSardines(Point2D centre, ArrayList<PoissonEnnemi> poissons) {
        super(centre, new Point2D(35, 29));
        this.poissons = poissons;
        // La vélocité initiale est zéro (déjà le cas par défaut)
    }

    /**
     * À chaque image :
     * 1. champ électrique au centre de la boîte
     * 2. force = champ * charge, puis accélération = force / masse
     * 3. physique de base (vitesse, puis position)
     * 4. vitesse limitée à 400 px/s et rebond en haut et en bas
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

    /**
     * Rebondit sur le haut et le bas de l'écran : la vitesse verticale s'inverse.
     */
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