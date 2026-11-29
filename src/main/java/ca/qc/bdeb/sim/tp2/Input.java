package ca.qc.bdeb.sim.tp2;

import javafx.scene.input.KeyCode;

import java.util.HashSet;
import java.util.Set;

/**
 * Garde en mémoire l'état du clavier (classe statique, comme dans les notes).
 * Le Main modifie l'état, les objets du jeu le consultent.
 */
public class Input {
    // Touches actuellement enfoncées
    private static final Set<KeyCode> touches = new HashSet<>();
    // Touches enfoncées depuis la dernière image (pour P, D, F... qui doivent
    // agir UNE seule fois même si on garde le doigt dessus)
    private static final Set<KeyCode> touchesNouvelles = new HashSet<>();

    /** Vrai tant que la touche est maintenue. */
    public static boolean isKeyPressed(KeyCode code) {
        return touches.contains(code);
    }

    /** Vrai seulement à l'image où la touche vient d'être enfoncée. */
    public static boolean isKeyJustPressed(KeyCode code) {
        return touchesNouvelles.contains(code);
    }

    /** Appelée par le Main quand une touche est enfoncée ou relâchée. */
    public static void setKeyPressed(KeyCode code, boolean appuie) {
        if (appuie) {
            // Si elle n'était pas déjà enfoncée, c'est une nouvelle pression
            // (JavaFX répète l'événement quand on garde la touche)
            if (!touches.contains(code)) {
                touchesNouvelles.add(code);
            }
            touches.add(code);
        } else {
            touches.remove(code);
        }
    }

    /** À appeler à la fin de chaque image de jeu. */
    public static void viderTouchesNouvelles() {
        touchesNouvelles.clear();
    }

    /** Efface tout (au début d'une nouvelle partie). */
    public static void reset() {
        touches.clear();
        touchesNouvelles.clear();
    }
}