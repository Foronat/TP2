package ca.qc.bdeb.sim.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public abstract class ObjetDuJeu {
    protected Point2D position;      // coin haut-gauche de l'objet (coordonnées du monde)
    protected Point2D velocite;
    protected Point2D acceleration;
    protected Point2D taille;        // (largeur, hauteur)

    public ObjetDuJeu(Point2D position, Point2D taille) {
        this.position = position;
        this.taille = taille;
        this.velocite = Point2D.ZERO;
        this.acceleration = Point2D.ZERO;
    }

    /**
     * Met à jour la vitesse selon l'accélération,
     * puis la position selon la vitesse.
     */
    protected void updatePhysique(double deltaTemps) {
        velocite = velocite.add(acceleration.multiply(deltaTemps));
        position = position.add(velocite.multiply(deltaTemps));
    }

    /**
     * Par défaut, un objet ne fait que subir les lois de la physique.
     * À redéfinir dans les sous-classes au besoin (avec super.update()).
     */
    public void update(double deltaTemps) {
        updatePhysique(deltaTemps);
    }

    /**
     * Dessine l'objet à l'écran. À redéfinir dans les sous-classes.
     */
    public abstract void draw(GraphicsContext context, Camera camera);

    // ----- Getters de lecture facile -----

    public double getGauche() {
        return position.getX();
    }

    public double getDroite() {
        return position.getX() + taille.getX();
    }

    public Point2D getAcceleration() {
        return acceleration;
    }

    public double getHaut() {
        return position.getY();
    }

    public double getBas() {
        return position.getY() + taille.getY();
    }

    public Point2D getCentre() {
        return position.add(taille.multiply(1 / 2.0));
    }

    public Point2D getPosition() {
        return position;
    }

    public Point2D getVelocite() {
        return velocite;
    }

    public Point2D getTaille() {
        return taille;
    }

    // ----- Collisions -----

    /**
     * Collision entre deux rectangles : il n'y a PAS de collision si un des
     * quatre cas suivants est vrai.
     */
    public boolean enCollisionAvec(ObjetDuJeu autre) {
        return !(this.getDroite() < autre.getGauche()
                || autre.getDroite() < this.getGauche()
                || this.getBas() < autre.getHaut()
                || autre.getBas() < this.getHaut());
    }

    // ----- Affichage -----

    /**
     * Dessine une image à la position de l'objet, selon la caméra.
     * Évite de répéter ce code dans chaque sous-classe.
     */
    protected void dessinerImage(GraphicsContext context, Camera camera, Image image) {
        var coordoEcran = camera.coordoEcran(position);
        context.drawImage(image,
                coordoEcran.getX(), coordoEcran.getY(),
                taille.getX(), taille.getY());
    }

    /**
     * Contour jaune du rectangle de collision (mode débogage).
     */
    public void drawDebug(GraphicsContext context, Camera camera) {
        var coordoEcran = camera.coordoEcran(position);
        context.setStroke(Color.YELLOW);
        context.strokeRect(
                coordoEcran.getX(), coordoEcran.getY(),
                taille.getX(), taille.getY());
    }
}