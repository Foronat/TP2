package ca.qc.bdeb.sim.tp2;

import ca.qc.bdeb.sim.tp2.copie.Balle;
import javafx.geometry.Point2D;
import javafx.scene.Camera;
import javafx.scene.canvas.GraphicsContext;

public abstract class ObjetDuJeu {
    protected Point2D position;
    protected Point2D velocite;
    protected Point2D acceleration;
    protected Point2D taille;
    private double demiLargeur = taille.getX() / 2.0;
    private double demiHauteur = taille.getY()/2.0;

    public void UpdatePhysique(double deltaTemps) {
        velocite = velocite.add(acceleration.multiply(deltaTemps));
        position = position.add(velocite.multiply(deltaTemps));
    }
    public void Update(double deltaTemps){
        UpdatePhysique(deltaTemps);
    }
    public Point2D getGauche() {
        return new Point2D(position.getX() - demiLargeur, position.getY());
    }
    public Point2D getDroite() {
        return new Point2D(position.getX() + demiLargeur, position.getY());
    }
    public Point2D getHaut(){
        return new Point2D(position.getX(),position.getY()+demiHauteur);
    }
    public Point2D getBas(){
        return new Point2D(position.getX(),position.getY()-demiHauteur);
    }
    public Point2D getCentre(){
        return new Point2D(demiLargeur,demiHauteur);
    }
    public boolean enCollisionAvec(ObjetDuJeu autre) {
        var difference = position.subtract(autre.position);
        double distanceCarree = difference.dotProduct(difference);
        double sommeRayons = (this.getCentre().distance(this.getDroite())) + (autre.getCentre().distance(autre.getDroite()));
        return distanceCarree < sommeRayons * sommeRayons;
    }


}

