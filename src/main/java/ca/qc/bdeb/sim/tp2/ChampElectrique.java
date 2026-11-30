package ca.qc.bdeb.sim.tp2;

import javafx.geometry.Point2D;

import java.util.ArrayList;

/**
 * Calcul du champ électrique créé par les poissons ennemis.
 * Seuls les poissons créent un champ (les sardines n'influencent personne).
 */
public class ChampElectrique {
    // Constante de proportionnalité. Le TP ne donne pas de valeur :
    // à ajuster en regardant le débogage (touche F) pour que le jeu soit agréable.
    private static final double K = 50;

    // Charge des poissons (négative, donc ils attirent les sardines positives)
    private static final double CHARGE_POISSON = -900;

    /**
     * Champ électrique total à une position, c'est la somme des champs
     * de tous les poissons.
     */
    public static Point2D champElectrique(ArrayList<PoissonEnnemi> poissons, Point2D position) {
        Point2D total = new Point2D(0, 0);

        for (var poisson : poissons) {
            // Vecteur qui va du poisson vers le point
            Point2D versPoint = position.subtract(poisson.getCentre());

            // Si on est trop proche, on considère une distance de 1 px (évite l'infini)
            double distance = Math.max(1, versPoint.magnitude());

            // Module du champ : k * |q| / r²
            // La charge est négative : en multipliant par la charge (et non sa valeur
            // absolue), le champ pointe VERS le poisson, donc les sardines sont attirées
            double module = K * CHARGE_POISSON / (distance * distance);

            // Direction : vecteur unitaire du poisson vers le point
            Point2D direction = versPoint.normalize();

            total = total.add(direction.multiply(module));
        }
        return total;
    }
}