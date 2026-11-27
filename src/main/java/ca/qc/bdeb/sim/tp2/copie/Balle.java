package ca.qc.bdeb.sim.tp2.copie;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Balle {
    private Point2D position;
    private Point2D velocite;
    private Point2D acceleration = new Point2D(0, 500);
    private double rayon;
    private Color couleur;

    public Balle(Point2D position, Point2D velocite, double rayon, Color couleur) {
        this.position = position;
        this.velocite = velocite;
        this.couleur = couleur;
        this.rayon = rayon;
    }
//e
    public boolean enCollisionAvec(Balle autre) {
        var difference = position.subtract(autre.position);
        double distanceCarree = difference.dotProduct(difference);
        double sommeRayons = this.rayon + autre.rayon;
        return distanceCarree < sommeRayons * sommeRayons;
    }
    public void testCollision(Balle autre) {
        if (this.enCollisionAvec(autre)) {
            velocite = new Point2D(-velocite.getX(), velocite.getY());
// formules pour calculer les
// nouvelles vitesses des balles ici
        }
    }



    /**
     * Met à jour la position et la vitesse de la balle
     *
     * @param deltaTemps Temps écoulé depuis le dernier update() en secondes
     */
    public void update(double deltaTemps) {

        // Mise à jour de la position selon le temps écoulé
        velocite = velocite.add(acceleration.multiply(deltaTemps));

        // Mise à jour de la position selon le temps écoulé
        position = position.add(velocite.multiply(deltaTemps));



        // Rebonds sur les murs
        if (position.getX() - rayon < 0
                || position.getX() + rayon > ScratchAnimations.WIDTH)
            velocite = new Point2D(-velocite.getX(), velocite.getY());
        if (position.getY() - rayon < 0
                || position.getY() + rayon > ScratchAnimations.HEIGHT)
            velocite = new Point2D(velocite.getX(), -velocite.getY());
        // Assure que la balle ne termine pas hors de l'écran
        position = new Point2D(
                Math.clamp(position.getX(), rayon, ScratchAnimations.WIDTH - rayon),
                Math.clamp(position.getY(), rayon, ScratchAnimations.HEIGHT - rayon)
        );

    }


    /**
     * Dessine la balle à l' écran, centrée en sur this. position,
     * selon sa couleur et son rayon
     */
    public void draw(GraphicsContext context) {
        context.setFill(couleur);
        context.fillOval(
                position.getX() - rayon, // x
                position.getY() - rayon, // y
                rayon * 2, // largeur
                rayon * 2 // hauteur
        );
    }

}