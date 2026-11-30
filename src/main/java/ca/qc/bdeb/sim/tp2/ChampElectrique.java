package ca.qc.bdeb.sim.tp2;

import javafx.geometry.Point2D;

import java.util.ArrayList;


public class ChampElectrique {
    // taille du champ
    private static final double K = 80;

    // Charge des poissons, negative attire les positive
    private static final double CHARGE_POISSON = -900;


    public static Point2D champElectrique(ArrayList<PoissonEnnemi> poissons, Point2D position) {
        Point2D total = new Point2D(0, 0);

        for (var poisson : poissons) {
            // vecteur du poisson
            Point2D versPoint = position.subtract(poisson.getCentre());

            // marge d'erreur si on est trop proche de 1px vers l'infini
            double distance = Math.max(1, versPoint.magnitude());

            // charge négative, en multipliant par la charge le champ pointe vers le poisson
            double module = K * CHARGE_POISSON / (distance * distance);

            //diviser par distance pour obtenir un vecteur pas directment multiplié
            total = total.add(versPoint.multiply(module / distance));
        }
        return total;
    }
}


