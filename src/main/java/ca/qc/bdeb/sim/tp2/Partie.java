package ca.qc.bdeb.sim.tp2;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

public class Partie {
    // Les trois états possibles de la partie
    private enum Etat {EN_COURS, PAUSE, FIN}

    private static final double DUREE_MESSAGE_NIVEAU = 4; // secondes
    private static final double DUREE_FIN_PARTIE = 3;     // secondes
    private static final double LARGEUR_BARRE_VIE = 150;  // px

    private final Gontrand gontrand;
    private Niveau niveau;
    private Etat etat = Etat.EN_COURS;
    private double tempsFin = 0;           // temps écoulé depuis la fin de la partie
    private boolean debug = false;         // touche D
    private boolean debugChamp = false;    // touche F

    // démarre une partie
    public Partie() {
        gontrand = new Gontrand();
        niveau = new Niveau(1, gontrand);
    }


   // faire avancer d'une image
    public void update(double deltaTemps) {
        gererTouches();

        if (etat == Etat.EN_COURS) {
            niveau.update(deltaTemps);

            if (gontrand.getVies() <= 0) {
                etat = Etat.FIN;
            } else if (niveau.finNiveau()) {
                niveauSuivant();
            }
        } else if (etat == Etat.FIN) {
            tempsFin += deltaTemps;
        }

        Input.viderTouchesNouvelles();
    }


    private void gererTouches() {
        // entre EN_COURS et PAUSE
        if (Input.isKeyJustPressed(KeyCode.P)) {
            if (etat == Etat.EN_COURS) {
                etat = Etat.PAUSE;
            } else if (etat == Etat.PAUSE) {
                etat = Etat.EN_COURS;
            }
        }

        // affichages de débogage
        if (Input.isKeyJustPressed(KeyCode.D)) {
            debug = !debug;
        }
        if (Input.isKeyJustPressed(KeyCode.F)) {
            debugChamp = !debugChamp;
        }

        // Débogage de la logique quand on joue
        if (etat == Etat.EN_COURS) {
            if (Input.isKeyJustPressed(KeyCode.Q)) {
                gontrand.setTypeProjectile(TypeProjectile.ETOILE);
            }
            if (Input.isKeyJustPressed(KeyCode.W)) {
                gontrand.setTypeProjectile(TypeProjectile.HIPPOCAMPES);
            }
            if (Input.isKeyJustPressed(KeyCode.E)) {
                gontrand.setTypeProjectile(TypeProjectile.SARDINES);
            }
            if (Input.isKeyJustPressed(KeyCode.R)) {
                gontrand.redonnerVies();
            }
            if (Input.isKeyJustPressed(KeyCode.T)) {
                niveauSuivant();
            }
        }
    }


    private void niveauSuivant() {
        niveau = new Niveau(niveau.getNumero() + 1, gontrand);
    }


    public boolean doitRetournerAccueil() {
        return etat == Etat.FIN && tempsFin >= DUREE_FIN_PARTIE;
    }


    public void draw(GraphicsContext context) {
        niveau.draw(context);
        dessinerBarreDeVie(context);

        // Message du début de niveau pendant 4 secondes
        if (niveau.getTempsTotal() < DUREE_MESSAGE_NIVEAU) {
            dessinerTexteCentre(context, "NIVEAU " + niveau.getNumero(), Color.WHITE, 40);
        }

        if (debug) {
            niveau.drawDebug(context);
            dessinerTexteDebug(context);
        }
        if (debugChamp) {
            niveau.drawChampElectrique(context);
        }

        if (etat == Etat.PAUSE) {
            context.setFill(Color.BLACK);
            context.fillRect(0, 0, Camera.LARGEUR_FENETRE, Camera.HAUTEUR_FENETRE);
            dessinerTexteCentre(context, "PAUSE", Color.WHITE, 40);
        } else if (etat == Etat.FIN) {
            dessinerTexteCentre(context, "FIN DE PARTIE", Color.DARKRED, 60);
        }
    }

    /**
     * Barre de vie (150 px de large, remplie selon les vies restantes)
     * et icône du projectile actuel.
     */
    private void dessinerBarreDeVie(GraphicsContext context) {
        double largeurRemplie = LARGEUR_BARRE_VIE * gontrand.getVies() / Gontrand.VIES_MAX;
        context.setFill(Color.WHITE);
        context.fillRect(10, 10, largeurRemplie, 15);

        // Le contour de la barre complète est toujours dessiné
        context.setStroke(Color.WHITE);
        context.strokeRect(10, 10, LARGEUR_BARRE_VIE, 15);
        context.drawImage(gontrand.getTypeProjectile().getImage(),
                10 + LARGEUR_BARRE_VIE + 10, 5, 25, 25);
    }

    private void dessinerTexteDebug(GraphicsContext context) {
        context.setFill(Color.WHITE);
        context.setFont(Font.font(11));
        context.setTextAlign(TextAlignment.LEFT); // l'alignement est conservé d'un dessin à l'autre
        context.fillText("NB Poissons: " + niveau.getNombrePoissons(), 10, 45);
        context.fillText("NB Projectiles: " + niveau.getNombreProjectiles(), 10, 58);
        context.fillText("Position Gontrand: " + niveau.getPourcentageParcouru() + "%", 10, 71);
    }

    private void dessinerTexteCentre(GraphicsContext context, String texte, Color couleur, double taille) {
        context.setFill(couleur);
        context.setFont(Font.font(taille));
        context.setTextAlign(TextAlignment.CENTER);
        context.fillText(texte, Camera.LARGEUR_FENETRE / 2.0, Camera.HAUTEUR_FENETRE / 2.0);
    }
}