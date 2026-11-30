package ca.qc.bdeb.sim.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class UtilitairesDessins {
    private UtilitairesDessins() {}

    public static void dessinerVecteurForce(Point2D origineEcran, Point2D vecteur, GraphicsContext context) {
        if (vecteur.getX() != vecteur.getX()) {
            throw new IllegalArgumentException("Erreur dans les maths, probablement due à une division par zéro");
        }

        double longueurMax = 80;
        double forceMax = 80;

        // calcule la longueur du vecteur comme un pourcentage de la force maximale affichée
        double pourcentage = Math.clamp(vecteur.magnitude(), 0, forceMax) / forceMax;

        dessinerVecteur(
                origineEcran,
                vecteur.normalize().multiply(pourcentage * longueurMax),
                context);
    }

    private static void dessinerVecteur(Point2D origineEcran, Point2D vecteur, GraphicsContext context) {
        final double rayon = 1.5;
        var finEcran = origineEcran.add(vecteur);

        context.save();
        context.setStroke(Color.CORAL);
        context.setFill(Color.CORAL);
        context.setLineWidth(2);

        // Base du vecteur
        context.fillOval(
                origineEcran.getX() - rayon, origineEcran.getY() - rayon,
                rayon * 2, rayon * 2);

        // taille du vecteur proche de zéro
        if (vecteur.dotProduct(vecteur) < rayon * rayon) {
			context.restore();
            return;
		}

        context.strokeLine(
                origineEcran.getX(), origineEcran.getY(),
                finEcran.getX(), finEcran.getY()
        );

        // bout de la flèche
        context.translate(finEcran.getX(), finEcran.getY());
        context.rotate(Math.toDegrees(Math.atan2(vecteur.getY(), vecteur.getX())));
        context.fillPolygon(
                new double[]{
                        0, 10, 0
                },
                new double[]{
                        -10, 0, 10
                },
                3);

        context.restore();
    }
}
