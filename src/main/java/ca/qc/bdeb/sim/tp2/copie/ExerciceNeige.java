package ca.qc.bdeb.sim.tp2.copie;


import ca.qc.bdeb.sim.tp2.Input;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.util.Random;

public class ExerciceNeige extends Application {
    public static final double WIDTH = 640, HEIGHT = 480;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        var root = new Pane();
        var scene = new Scene(root, WIDTH, HEIGHT);
        var canvas = new Canvas(WIDTH, HEIGHT);
        root.getChildren().add(canvas);
        var context = canvas.getGraphicsContext2D();

        Flocon[] flocons = new Flocon[1000];
        Personnage perso = new Personnage();

        for (int i = 0; i < flocons.length; i++) {
            Random rnd = new Random();
            int choix = rnd.nextInt(3);

            switch (choix) {
                case 0 -> flocons[i] = new Flocon();
                case 1 -> flocons[i] = new Grele();
                case 2 -> flocons[i] = new FloconOscillant();
            }
        }




        var timer = new AnimationTimer() {
            long lastTime = System.nanoTime();

            @Override
            public void handle(long now) {
                scene.setOnKeyPressed((e) -> {
                    System.out.println(e.getCode());
                    if (e.getCode() == KeyCode.ESCAPE) {
// Ferme JavaFXsou
                        Platform.exit();
                    } else {
                        Input.setKeyPressed(e.getCode(), true);
                    }
                });
                scene.setOnKeyReleased((e) -> {
                    Input.setKeyPressed(e.getCode(), false);
                   // System.out.println(e.getCode());
                });


                double deltaTemps = (now - lastTime) * 1e-9;



                // -- Update --
                for (var flocon : flocons)
                    flocon.update(deltaTemps);
               perso.update(deltaTemps);





                // -- Dessin --
                // Arrière-plan
                context.setFill(Color.gray(0.2));
                context.fillRect(0, 0, WIDTH, HEIGHT);

                for (var flocon : flocons)
                    flocon.draw(context);
                perso.draw(context);

                lastTime = now;
            }
        };
        timer.start();


        primaryStage.setScene(scene);
        primaryStage.setTitle("Animations!");
        primaryStage.show();
    }
}