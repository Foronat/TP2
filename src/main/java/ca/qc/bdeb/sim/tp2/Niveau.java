package ca.qc.bdeb.sim.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.Random;

/**
 * Un niveau du jeu : les poissons, projectiles, baril, décors, la caméra
 * et la couleur de fond. Pour recommencer un niveau de zéro, on crée un nouveau Niveau.
 */
public class Niveau {
    // Le niveau est 8 fois plus large que la fenêtre
    public static final double LARGEUR_NIVEAU = 8 * Camera.LARGEUR_FENETRE;

    private final Random random = new Random();

    private final int numero;
    private final Gontrand gontrand;
    private final Camera camera = new Camera();
    private final Color couleurFond;

    private double tempsTotal = 0;          // temps écoulé depuis le début du niveau
    private double tempsAvantGroupe;        // compte à rebours avant le prochain groupe de poissons

    private final ArrayList<PoissonEnnemi> poissons = new ArrayList<>();
    private final ArrayList<Projectile> projectiles = new ArrayList<>();
    private final ArrayList<ElementDecor> decors = new ArrayList<>();
    private final Baril baril;

    /**
     * Crée un niveau et replace Gontrand au début.
     */
    public Niveau(int numero, Gontrand gontrand) {
        this.numero = numero;
        this.gontrand = gontrand;
        gontrand.recommencerNiveau();

        // Couleur de fond bleue au hasard : teinte entre 190 et 270
        couleurFond = Color.hsb(190 + random.nextDouble() * 80, 0.84, 1.0);

        // Le baril est placé entre 1/5 et 4/5 de la largeur du niveau
        double xBaril = LARGEUR_NIVEAU / 5.0 + random.nextDouble() * (LARGEUR_NIVEAU * 3 / 5.0);
        baril = new Baril(xBaril);

        creerDecors();
        tempsAvantGroupe = calculerIntervalle(numero);
    }

    /**
     * Nombre de secondes entre deux groupes de poissons : 0.75 + 1/√niveau.
     * Static pour pouvoir la tester facilement.
     */
    public static double calculerIntervalle(int numeroNiveau) {
        return 0.75 + 1 / Math.sqrt(numeroNiveau);
    }

    /**
     * Place les algues et le corail de gauche à droite sur tout le niveau.
     */
    private void creerDecors() {
        double x = 0;
        while (x < LARGEUR_NIVEAU) {
            decors.add(new ElementDecor(x));
            // Prochaine image : après la droite de celle-ci (80 px de large)
            // plus un espacement au hasard entre 50 et 100 px
            x += 80 + 50 + random.nextDouble() * 50;
        }
    }

    // ----- Logique -----

    /**
     * Fait avancer tout le niveau d'une image.
     */
    public void update(double deltaTemps) {
        tempsTotal += deltaTemps;

        // 1. Gontrand : déplacement, limites, tir
        gontrand.update(deltaTemps);
        gontrand.limiterDeplacement(camera, LARGEUR_NIVEAU);
        if (Input.isKeyPressed(KeyCode.SPACE)) {
            projectiles.addAll(gontrand.tirer(poissons));
        }

        // 2. La caméra suit Gontrand
        camera.update(gontrand, LARGEUR_NIVEAU);

        // 3. Nouveaux poissons à intervalle régulier
        tempsAvantGroupe -= deltaTemps;
        if (tempsAvantGroupe <= 0) {
            creerGroupeDePoissons();
            tempsAvantGroupe += calculerIntervalle(numero);
        }

        // 4. Mise à jour de tous les objets
        for (var poisson : poissons) {
            poisson.update(deltaTemps);
        }
        for (var projectile : projectiles) {
            projectile.update(deltaTemps);
        }
        baril.update(deltaTemps);

        // 5. Collisions puis nettoyage
        testerCollisions();
        retirerObjetsInutiles();
    }

    /**
     * Crée entre 1 et 5 poissons qui arrivent depuis la droite de l'écran.
     */
    private void creerGroupeDePoissons() {
        int nombre = 1 + random.nextInt(5); // 1 à 5
        double xDepart = camera.getX() + Camera.LARGEUR_FENETRE;
        for (int i = 0; i < nombre; i++) {
            poissons.add(new PoissonEnnemi(numero, xDepart));
        }
    }

    /**
     * Teste toutes les collisions du niveau.
     */
    private void testerCollisions() {
        // Projectile touche poisson : le poisson disparaît, le projectile continue
        for (var projectile : projectiles) {
            poissons.removeIf(poisson -> projectile.enCollisionAvec(poisson));
        }

        // Poisson touche Gontrand : il perd une vie (ignoré s'il est invincible)
        for (var poisson : poissons) {
            if (gontrand.enCollisionAvec(poisson)) {
                gontrand.perdreVie();
            }
        }

        // Gontrand touche le baril (pas encore utilisé) : nouveau projectile
        if (!baril.estUtilise() && gontrand.enCollisionAvec(baril)) {
            baril.utiliser();
            gontrand.changerProjectile();
        }
    }

    /**
     * Retire des listes les objets qui ne serviront plus (mémoire).
     */
    private void retirerObjetsInutiles() {
        // Un poisson est inutile quand il est complètement sorti par la gauche
        poissons.removeIf(poisson -> poisson.getDroite() < camera.getX());
        // Un projectile est inutile dès qu'il n'est plus visible à l'écran
        projectiles.removeIf(projectile -> projectile.estSorti(camera));
    }

    /**
     * Vrai quand Gontrand touche le côté droit du niveau.
     */
    public boolean estTermine() {
        return gontrand.getDroite() >= LARGEUR_NIVEAU;
    }

    // ----- Affichage -----

    /**
     * Dessine le fond et tous les objets du niveau.
     * L'ordre compte : ce qui est dessiné en dernier est devant.
     */
    public void draw(GraphicsContext context) {
        // Fond uni
        context.setFill(couleurFond);
        context.fillRect(0, 0, Camera.LARGEUR_FENETRE, Camera.HAUTEUR_FENETRE);

        for (var decor : decors) {
            // On saute les décors hors de l'écran (inutile de les dessiner)
            if (camera.estVisible(decor)) {
                decor.draw(context, camera);
            }
        }
        baril.draw(context, camera);
        for (var poisson : poissons) {
            poisson.draw(context, camera);
        }
        for (var projectile : projectiles) {
            projectile.draw(context, camera);
        }
        gontrand.draw(context, camera);
    }

    /**
     * Mode débogage : rectangles de collision jaunes et ligne à 20 % de l'écran.
     * Les décors n'ont pas de collision, on ne les dessine pas.
     */
    public void drawDebug(GraphicsContext context) {
        gontrand.drawDebug(context, camera);
        baril.drawDebug(context, camera);
        for (var poisson : poissons) {
            poisson.drawDebug(context, camera);
        }
        for (var projectile : projectiles) {
            projectile.drawDebug(context, camera);
        }

        // Ligne verticale jaune à 20 % de l'écran
        double xLigne = Camera.LARGEUR_FENETRE * 0.2;
        context.setStroke(Color.YELLOW);
        context.strokeLine(xLigne, 0, xLigne, Camera.HAUTEUR_FENETRE);
    }

    /**
     * Débogage du champ électrique : un vecteur tous les 50 px,
     * plus l'accélération de chaque boîte de sardines.
     */
    public void drawChampElectrique(GraphicsContext context) {
        for (double xEcran = 0; xEcran < Camera.LARGEUR_FENETRE; xEcran += 50) {
            for (double y = 0; y < Camera.HAUTEUR_FENETRE; y += 50) {
                var positionEcran = new Point2D(xEcran, y);
                // Position réelle dans le monde = position écran + position de la caméra
                var positionMonde = new Point2D(xEcran + camera.getX(), y);
                Point2D champ = ChampElectrique.champElectrique(poissons, positionMonde);
                UtilitairesDessins.dessinerVecteurForce(positionEcran, champ, context);
            }
        }
        // Accélération des sardines
        for (var projectile : projectiles) {
            if (projectile instanceof BoiteSardines) {
                var positionEcran = camera.coordoEcran(projectile.getCentre());
                UtilitairesDessins.dessinerVecteurForce(positionEcran, projectile.getAcceleration(), context);
            }
        }
    }

    // ----- Getters -----

    public int getNumero() {
        return numero;
    }

    public double getTempsTotal() {
        return tempsTotal;
    }

    public int getNombrePoissons() {
        return poissons.size();
    }

    public int getNombreProjectiles() {
        return projectiles.size();
    }

    /** Position de Gontrand dans le niveau, en pourcentage (0 à 100). */
    public double getPourcentageParcouru() {
        return gontrand.getGauche() / LARGEUR_NIVEAU * 100;
    }
}