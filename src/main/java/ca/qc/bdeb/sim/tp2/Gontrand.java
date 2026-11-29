package ca.qc.bdeb.sim.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;

import java.util.ArrayList;

/**
 * Le héros du jeu. Se déplace avec les flèches (par accélération),
 * lance des projectiles, perd des vies et devient invincible après un coup.
 */
public class Gontrand extends ObjetDuJeu {
    // ----- Constantes -----
    public static final int VIES_MAX = 4;
    private static final double ACCELERATION = 1000;      // px/s² quand on appuie
    private static final double DECELERATION = 500;       // px/s² quand on relâche
    private static final double VITESSE_MAX = 300;        // px/s dans chaque direction
    private static final double DUREE_INVINCIBLE = 2.0;   // secondes
    private static final double DUREE_CLIGNOTEMENT = 0.25; // secondes
    private static final double DELAI_ENTRE_TIRS = 0.5;   // secondes

    // Images chargées une seule fois (static)
    private static final Image IMAGE_REPOS = new Image("gontrand.png");
    private static final Image IMAGE_AVANT = new Image("gontrand-avant.png");
    private static final Image IMAGE_OUTCH = new Image("gontrand-outch.png");

    // ----- Attributs -----
    private int vies = VIES_MAX;
    // Temps écoulé depuis le dernier coup reçu. Au départ, on met la durée
    // complète pour que Gontrand ne soit PAS invincible.
    private double tempsDepuisCoup = DUREE_INVINCIBLE;
    // Temps écoulé depuis le dernier tir (au départ, il peut tirer tout de suite)
    private double tempsDepuisTir = DELAI_ENTRE_TIRS;
    private TypeProjectile typeProjectile = TypeProjectile.ETOILE;

    /**
     * Crée Gontrand tout à gauche, au milieu verticalement.
     */
    public Gontrand() {
        super(new Point2D(0, (Camera.HAUTEUR_FENETRE - 90) / 2.0), new Point2D(102, 90));
    }

    /**
     * Met à jour Gontrand : lit le clavier, change l'accélération,
     * applique la physique et limite la vitesse.
     */
    @Override
    public void update(double deltaTemps) {
        // Les chronomètres avancent
        tempsDepuisCoup += deltaTemps;
        tempsDepuisTir += deltaTemps;

        // Lecture du clavier
        boolean gauche = Input.isKeyPressed(KeyCode.LEFT);
        boolean droite = Input.isKeyPressed(KeyCode.RIGHT);
        boolean haut = Input.isKeyPressed(KeyCode.UP);
        boolean bas = Input.isKeyPressed(KeyCode.DOWN);

        // Même logique pour les deux axes : on réutilise la même méthode
        acceleration = new Point2D(
                calculerAcceleration(velocite.getX(), gauche, droite),
                calculerAcceleration(velocite.getY(), haut, bas));

        Point2D vitesseAvant = velocite;

        // Physique de base (vitesse += accélération, position += vitesse)
        super.update(deltaTemps);

        // Si on a relâché les touches et que la vitesse a changé de signe,
        // c'est qu'on a dépassé zéro : on arrête complètement sur cet axe
        double vx = arreterSiInversion(vitesseAvant.getX(), velocite.getX(), gauche || droite);
        double vy = arreterSiInversion(vitesseAvant.getY(), velocite.getY(), haut || bas);

        // Vitesse maximale dans chaque direction
        velocite = new Point2D(
                Math.clamp(vx, -VITESSE_MAX, VITESSE_MAX),
                Math.clamp(vy, -VITESSE_MAX, VITESSE_MAX));
    }

    /**
     * Calcule l'accélération sur UN axe.
     * Utilisée pour X (gauche/droite) et pour Y (haut/bas).
     *
     * @param vitesse  vitesse actuelle sur cet axe
     * @param negatif  vrai si la touche vers le négatif (gauche ou haut) est appuyée
     * @param positif  vrai si la touche vers le positif (droite ou bas) est appuyée
     */
    private double calculerAcceleration(double vitesse, boolean negatif, boolean positif) {
        if (negatif) {
            return -ACCELERATION;
        } else if (positif) {
            return ACCELERATION;
        } else if (Math.abs(vitesse) > 0.5) {
            // Aucune touche : on freine, donc accélération en sens inverse
            return vitesse > 0 ? -DECELERATION : DECELERATION;
        } else {
            // Presque arrêté : plus d'accélération
            return 0;
        }
    }

    /**
     * Retourne 0 si aucune touche n'est appuyée et que la vitesse vient de
     * changer de signe (on a freiné trop loin). Sinon retourne la vitesse telle quelle.
     */
    private double arreterSiInversion(double avant, double apres, boolean toucheAppuyee) {
        if (!toucheAppuyee && avant * apres <= 0) {
            return 0;
        }
        return apres;
    }

    /**
     * Garde Gontrand dans le niveau et dans l'écran.
     * Il ne peut pas reculer plus loin que la gauche de la caméra.
     * À appeler après update().
     */
    public void limiterDeplacement(Camera camera, double largeurNiveau) {
        double x = Math.clamp(position.getX(), camera.getX(), largeurNiveau - taille.getX());
        double y = Math.clamp(position.getY(), 0, Camera.HAUTEUR_FENETRE - taille.getY());

        // Si un mur nous a arrêtés sur un axe, la vitesse sur cet axe tombe à zéro
        double vx = (x != position.getX()) ? 0 : velocite.getX();
        double vy = (y != position.getY()) ? 0 : velocite.getY();

        position = new Point2D(x, y);
        velocite = new Point2D(vx, vy);
    }

    /**
     * Essaie de lancer des projectiles. Retourne une liste vide si Gontrand
     * a tiré il y a moins de 0.5 s.
     */
    public ArrayList<Projectile> tirer(ArrayList<PoissonEnnemi> poissons) {
        if (tempsDepuisTir < DELAI_ENTRE_TIRS) {
            return new ArrayList<>();
        }
        tempsDepuisTir = 0;
        // Les projectiles partent du centre de Gontrand
        return typeProjectile.creerProjectiles(getCentre(), poissons);
    }

    /**
     * Gontrand perd une vie, sauf s'il est déjà invincible.
     */
    public void perdreVie() {
        if (estInvincible()) {
            return;
        }
        vies--;
        tempsDepuisCoup = 0;
    }

    /** Vrai pendant les 2 secondes qui suivent un coup. */
    public boolean estInvincible() {
        return tempsDepuisCoup < DUREE_INVINCIBLE;
    }

    /** Redonne toutes les vies (touche R de débogage). */
    public void redonnerVies() {
        vies = VIES_MAX;
    }

    /** Change pour un projectile différent de l'actuel (quand on touche un baril). */
    public void changerProjectile() {
        typeProjectile = typeProjectile.autreAuHasard();
    }

    /**
     * Replace Gontrand au début d'un niveau (tout à gauche, au milieu).
     * Il garde ses vies et son projectile.
     */
    public void recommencerNiveau() {
        position = new Point2D(0, (Camera.HAUTEUR_FENETRE - taille.getY()) / 2.0);
        velocite = Point2D.ZERO;
        acceleration = Point2D.ZERO;
    }

    /**
     * Dessine Gontrand. Pendant l'invincibilité, il clignote
     * (0.25 s visible, 0.25 s invisible, ...) et affiche l'image « outch ».
     */
    @Override
    public void draw(GraphicsContext context, Camera camera) {
        if (estInvincible()) {
            // Numéro de la période de 0.25 s : pair = visible, impair = invisible
            int periode = (int) (tempsDepuisCoup / DUREE_CLIGNOTEMENT);
            if (periode % 2 == 1) {
                return; // invisible : on ne dessine rien
            }
            dessinerImage(context, camera, IMAGE_OUTCH);
        } else if (velocite.getX() > 0) {
            dessinerImage(context, camera, IMAGE_AVANT); // il avance
        } else {
            dessinerImage(context, camera, IMAGE_REPOS);
        }
    }

    // ----- Getters / setters -----

    public int getVies() {
        return vies;
    }

    public TypeProjectile getTypeProjectile() {
        return typeProjectile;
    }

    public void setTypeProjectile(TypeProjectile type) {
        this.typeProjectile = type;
    }
}