package ca.qc.bdeb.sim.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;

import java.util.ArrayList;

public class Gontrand extends ObjetDuJeu {
    // les constantes
    public static final int VIES_MAX = 4;
    private static final double ACCELERATION = 1000;      // px/s² quand on appuie
    private static final double DECELERATION = 500;       // px/s² quand on relâche
    private static final double VITESSE_MAX = 300;        // px/s dans chaque direction
    private static final double DUREE_INVINCIBLE = 2.0;   // secondes
    private static final double DUREE_CLIGNOTEMENT = 0.25; // secondes
    private static final double DELAI_ENTRE_TIRS = 0.5;   // secondes

    // charge les images
    private static final Image IMAGE_REPOS = new Image("gontrand.png");
    private static final Image IMAGE_AVANT = new Image("gontrand-avant.png");
    private static final Image IMAGE_OUTCH = new Image("gontrand-outch.png");

    private int vies = VIES_MAX;
    // invincibilité entre dommages
    private double tempsDepuisCoup = DUREE_INVINCIBLE;
    // temps entre tirs
    private double tempsDepuisTir = DELAI_ENTRE_TIRS;
    private TypeProjectile typeProjectile = TypeProjectile.ETOILE;

    // créer gontrand
    public Gontrand() {
        super(new Point2D(0, (Camera.HAUTEUR_FENETRE - 90) / 2.0), new Point2D(102, 90));
    }

    /**
     * update de gontrand selon la vitesse, accéleration et clavier
     */
    @Override
    public void update(double deltaTemps) {

        tempsDepuisCoup += deltaTemps;
        tempsDepuisTir += deltaTemps;

        // clavier
        boolean gauche = Input.isKeyPressed(KeyCode.LEFT);
        boolean droite = Input.isKeyPressed(KeyCode.RIGHT);
        boolean haut = Input.isKeyPressed(KeyCode.UP);
        boolean bas = Input.isKeyPressed(KeyCode.DOWN);

        acceleration = new Point2D(
                calculerAcceleration(velocite.getX(), gauche, droite),
                calculerAcceleration(velocite.getY(), haut, bas));

        Point2D vitesseAvant = velocite;

        // Physique de base (vitesse += accélération, position += vitesse)
        super.update(deltaTemps);

        // verifie si on a depasser zéro
        double vx = arreterSiInversion(vitesseAvant.getX(), velocite.getX(), gauche || droite);
        double vy = arreterSiInversion(vitesseAvant.getY(), velocite.getY(), haut || bas);

        // Vitesse maximale dans chaque direction
        velocite = new Point2D(
                Math.clamp(vx, -VITESSE_MAX, VITESSE_MAX),
                Math.clamp(vy, -VITESSE_MAX, VITESSE_MAX));
    }

    /**
     * calcule de l'accéleration sur l'axe
     * vitesse actuelle sur cet axe
     * négatif vrai si la touche vers le négatif (gauche ou haut) est appuyée
     * positif vrai si la touche vers le positif (droite ou bas) est appuyée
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


    private double arreterSiInversion(double avant, double apres, boolean toucheAppuyee) {
        if (!toucheAppuyee && avant * apres <= 0) {
            return 0;
        }
        return apres;
    }

     // Garde Gontrand dans le niveau et dans l'écran.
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
     * Essaie de lancer des projectiles. Retourne une liste vide si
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

   // perdre des vies
    public void perdreVie() {
        if (estInvincible()) {
            return;
        }
        vies--;
        tempsDepuisCoup = 0;
    }

    public boolean estInvincible() {
        return tempsDepuisCoup < DUREE_INVINCIBLE;
    }

    public void redonnerVies() {
        vies = VIES_MAX;
    }

    public void changerProjectile() {
        typeProjectile = typeProjectile.autreAuHasard();
    }

    // place gontrand au début du niveau
    public void recommencerNiveau() {
        position = new Point2D(0, (Camera.HAUTEUR_FENETRE - taille.getY()) / 2.0);
        velocite = Point2D.ZERO;
        acceleration = Point2D.ZERO;
    }

    // fait clignoter gontrand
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

    // getter/setter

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