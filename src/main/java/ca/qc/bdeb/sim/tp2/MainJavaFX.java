package ca.qc.bdeb.sim.tp2;

import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import java.util.Random;

/**
 * Point d'entrée du programme. Contient seulement du JavaFX :
 * la fenêtre et les trois scènes (accueil, infos, jeu).
 * Aucune logique de jeu ici : tout est dans la classe Partie.
 */
public class MainJavaFX extends Application {
    private static final double LARGEUR = Camera.LARGEUR_FENETRE; // 900
    private static final double HAUTEUR = Camera.HAUTEUR_FENETRE; // 520

    // Le bleu utilisé dans le logo, en notation web
    private static final Color BLEU_FOND = Color.LIGHTBLUE;

    private Stage stage;
    private final Random random = new Random();

    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Prépare la fenêtre et affiche l'écran d'accueil.
     */
    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;

        stage.setTitle("Gontrand le Flétan");
        stage.getIcons().add(new Image("gontrand.png"));
        stage.setResizable(false); // taille fixe, pas de redimensionnement
        stage.setScene(sceneAccueil());
        stage.show();
    }

    /**
     * Scène du jeu : un seul canvas qui occupe toute la fenêtre.
     * Une nouvelle Partie est créée à chaque appel, donc chaque clic
     * sur Jouer! commence une partie neuve.
     */
    private Scene sceneJeu() {
        var root = new Pane();
        var scene = new Scene(root, LARGEUR, HAUTEUR);
        var canvas = new Canvas(LARGEUR, HAUTEUR);
        root.getChildren().add(canvas);
        var context = canvas.getGraphicsContext2D();

        Input.reset(); // aucune touche « coincée » d'une partie précédente
        var partie = new Partie();

        // Boucle de jeu : toujours la même, peu importe le jeu
        var timer = new AnimationTimer() {
            long dernierTemps = System.nanoTime();

            @Override
            public void handle(long temps) {
                double deltaTemps = (temps - dernierTemps) * 1e-9;
                dernierTemps = temps;

                partie.update(deltaTemps);
                partie.draw(context);

                // Partie perdue et message de fin terminé : retour à l'accueil
                if (partie.doitRetournerAccueil()) {
                    stop();
                    stage.setScene(sceneAccueil());
                }
            }
        };
        timer.start();

        scene.setOnKeyPressed((e) -> toucheJeu(e.getCode(), timer));
        scene.setOnKeyReleased((e) -> Input.setKeyPressed(e.getCode(), false));
        return scene;
    }

    /**
     * Escape dans le jeu : on arrête l'AnimationTimer (important!) puis on
     * retourne à l'accueil. Toute autre touche est transmise à Input.
     */
    private void toucheJeu(KeyCode code, AnimationTimer timer) {
        if (code == KeyCode.ESCAPE) {
            timer.stop();
            stage.setScene(sceneAccueil());
        } else {
            Input.setKeyPressed(code, true);
        }
    }

    // ----- Scène 1 : Accueil -----

    /**
     * Écran d'accueil : logo, bouton Jouer! et bouton Infos.
     * Escape ferme le programme.
     */
    private Scene sceneAccueil() {
        var root = new StackPane();
        root.setStyle("-fx-background-color: #2A7FFF;");
        var scene = new Scene(root, LARGEUR, HAUTEUR);

        // Logo ajusté à la hauteur de la fenêtre (proportions conservées)
        var logo = new ImageView(new Image("logo.png"));
        logo.setFitHeight(HAUTEUR);
        logo.setPreserveRatio(true);

        var btnJouer = new Button("Jouer");
        btnJouer.setOnAction((e) -> stage.setScene(sceneJeu()));

        var btnInfos = new Button("Infos");
        btnInfos.setOnAction((e) -> stage.setScene(sceneInfos()));

        // Les deux boutons côte à côte, en bas de l'écran
        var boutons = new HBox(10, btnJouer, btnInfos);
        boutons.setAlignment(Pos.BOTTOM_CENTER);
        boutons.setPadding(new Insets(0, 0, 15, 0));

        root.getChildren().addAll(logo, boutons);

        scene.setOnKeyPressed((e) -> toucheAccueil(e.getCode()));
        return scene;
    }

    /**
     * Escape dans l'accueil : on ferme le programme.
     */
    private void toucheAccueil(KeyCode code) {
        if (code == KeyCode.ESCAPE) {
            Platform.exit();
        }
    }

    // ----- Scène 2 : Infos -----

    /**
     * Écran d'informations : titre, poisson au hasard, noms de l'équipe,
     * texte explicatif et bouton Retour. Escape retourne à l'accueil.
     */
    private Scene sceneInfos() {
        var root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setStyle(String.valueOf(Color.LIGHTBLUE));
        var scene = new Scene(root, LARGEUR, HAUTEUR);

        // Titre en très gros
        var titre = new Text("Gontrand le Flétan");
        titre.setFont(Font.font(56));

        // Un poisson ennemi au hasard (poisson1.png à poisson5.png)
        int numero = 1 + random.nextInt(5);
        var poisson = new ImageView(new Image("poisson" + numero + ".png"));
        return scene;
    }
}
