package ca.qc.bdeb.sim.tp2.copie;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.IOException;

public class ScratchAnimations extends Application {
    public static final int WIDTH = 640;
    public static final int HEIGHT = 480;
    GraphicsContext context;
    @Override
    public void start(Stage stage) throws IOException {
        var root = new Pane();
        var scene = new Scene(root, WIDTH, HEIGHT);
        var canvas = new Canvas(WIDTH, HEIGHT);
        root.getChildren().add(canvas);

        var contexte = canvas.getGraphicsContext2D();
        context = canvas.getGraphicsContext2D();
        contexte.setFill(Color.GREEN);

        var b1 = new Balle(
                new Point2D(90, 90),
                new Point2D(200, 200),
                20,
                Color.RED
        );

        var b2 = new Balle(
                new Point2D(430, 115),
                new Point2D(-200, 200),
                20,
                Color.GREEN
        );
        var b3 = new Balle(
                new Point2D(430, 115),
                new Point2D(-200, 200),
                20,
                Color.GREEN
        );

        var timer = new AnimationTimer() {

            private long dernierTemps = System.nanoTime();

            @Override
            public void handle(long now) {

                double deltaTemps = (now - dernierTemps) * 1e-9;

                b1.update(deltaTemps);
                b2.update(deltaTemps);
                b1.testCollision(b2);
                b2.testCollision(b1);
                contexte.clearRect(0, 0, WIDTH, HEIGHT);
                b1.draw(contexte);
                b2.draw(contexte);


                dernierTemps = now;

            }

        };
        timer.start();

        stage.setTitle("Animations");
        stage.setScene(scene);
        stage.show();
    }
}
