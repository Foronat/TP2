package ca.qc.bdeb.sim.tp2;

import javafx.scene.input.KeyCode;

import java.util.HashSet;
import java.util.Set;

/**
 * Garde en mémoire l'état du clavier (classe statique, comme dans les notes)
 * basé sur l'exercice animation 5
 */
public class Input {

    private static final Set<KeyCode> touches = new HashSet<>();

    private static final Set<KeyCode> touchesNouvelles = new HashSet<>();


    public static boolean isKeyPressed(KeyCode code) {
        return touches.contains(code);
    }

    // Vrai seulement à l'image où la touche vient d'être enfoncée
    public static boolean isKeyJustPressed(KeyCode code) {
        return touchesNouvelles.contains(code);
    }

    // Appelée par le Main quand une touche est enfoncée ou relâchée
    public static void setKeyPressed(KeyCode code, boolean appuie) {
        if (appuie) {
            // Si elle n'était pas déjà enfoncée, c'est une nouvelle pression
            if (!touches.contains(code)) {
                touchesNouvelles.add(code);
            }
            touches.add(code);
        } else {
            touches.remove(code);
        }
    }


    public static void viderTouchesNouvelles() {
        touchesNouvelles.clear();
    }

    // Efface tout (au début d'une nouvelle partie)
    public static void reset() {
        touches.clear();
        touchesNouvelles.clear();
    }
}