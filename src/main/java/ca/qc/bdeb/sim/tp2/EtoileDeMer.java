package ca.qc.bdeb.sim.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class EtoileDeMer extends Projectile {
    private static final Image IMAGE = new Image("etoile.png");
// sprite de l'étoile de mer
    public EtoileDeMer(Point2D centre) {
        super(centre, new Point2D(36, 35));
        velocite = new Point2D(800, 0);   // toujours vers la droite
    }

    @Override
    public void draw(GraphicsContext context, Camera camera) {
        dessinerImage(context, camera, IMAGE);
    }
}