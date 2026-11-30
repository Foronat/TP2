package ca.qc.bdeb.sim.tp2;

import javafx.geometry.Point2D;
import javafx.scene.image.Image;

import java.util.ArrayList;
import java.util.Random;

/**
 * Les trois sortes de projectiles. Chaque valeur sait comment créer
 * ses propres projectiles (une méthode différente par valeur).
 */
public enum TypeProjectile {
    ETOILE("etoile.png") {
        @Override
        public ArrayList<Projectile> creerProjectiles(Point2D centre, ArrayList<PoissonEnnemi> poissons) {
            var liste = new ArrayList<Projectile>();
            liste.add(new EtoileDeMer(centre));
            return liste;
        }
    },
    HIPPOCAMPES("hippocampe.png") {
        @Override
        public ArrayList<Projectile> creerProjectiles(Point2D centre, ArrayList<PoissonEnnemi> poissons) {
            // Un trio : trois hippocampes, chacun avec ses propres valeurs au hasard
            var liste = new ArrayList<Projectile>();
            for (int i = 0; i < 3; i++) {
                liste.add(new Hippocampe(centre));
            }
            return liste;
        }
    },
    SARDINES("sardines.png") {
        @Override
        public ArrayList<Projectile> creerProjectiles(Point2D centre, ArrayList<PoissonEnnemi> poissons) {
            var liste = new ArrayList<Projectile>();
            liste.add(new BoiteSardines(centre, poissons));
            return liste;
        }
    };

    private static final Random random = new Random();

    // Image affichée dans le coin de l'écran pour montrer le projectile actuel
    private final Image image;

    TypeProjectile(String fichierImage) {
        this.image = new Image(fichierImage);
    }

    /**
     * Crée les projectiles lancés depuis le centre de Gontrand.
     * La liste de poissons sert seulement aux boîtes de sardines (champ électrique).
     */
    public abstract ArrayList<Projectile> creerProjectiles(Point2D centre, ArrayList<PoissonEnnemi> poissons);

    public Image getImage() {
        return image;
    }

    /**
     * Retourne un type au hasard, différent de celui-ci
     * (utilisé quand Gontrand touche un baril).
     */
    public TypeProjectile autreAuHasard() {
        TypeProjectile[] valeurs = values();
        TypeProjectile choisi;
        do {
            choisi = valeurs[random.nextInt(valeurs.length)];
        } while (choisi == this);
        return choisi;
    }
}