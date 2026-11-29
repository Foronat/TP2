package ca.qc.bdeb.sim.tp2.copie;

import ca.qc.bdeb.sim.tp2.Input;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

public class Personnage {
    public static final Point2D VELOCITE_INITIALE = new Point2D(0, 100);

    // position = coin en haut à gauche du flocon
    protected Point2D position;
    protected Point2D taille;

    // Physique
    protected Point2D velocite = VELOCITE_INITIALE.add(new Point2D(Math.random() * 50 - 25, 0));
    protected Point2D acceleration = new Point2D(0, 0);

    protected Color color;
    boolean toucheLeSol=false;


    public Personnage() {
        this(100, 100, Color.rgb(125, 190, 225));
    }

    public Personnage(double w, double h, Color color) {
        this.position = new Point2D(0 * ExerciceNeige.WIDTH, 0 * ExerciceNeige.HEIGHT);
        this.taille = new Point2D(w, h);
        this.color = color;
    }
    public void update(double deltaTemps) {
        velocite = velocite.add(acceleration.multiply(deltaTemps));
        position = position.add(velocite.multiply(deltaTemps));

        boolean gauche = Input.isKeyPressed(KeyCode.LEFT);
        boolean droite = Input.isKeyPressed(KeyCode.RIGHT);
        if (position.getY() + taille.getY() > ExerciceNeige.HEIGHT) {
            toucheLeSol=true;
            velocite= new Point2D(velocite.getX(),  0);
        }
// Mouvement horizontal
        if (gauche)
            velocite = new Point2D(-100, velocite.getY());
        else if (droite)
            velocite = new Point2D(+100, velocite.getY());
        else // Pas de flèche appuyée
            velocite = new Point2D(0, velocite.getY());

        boolean jump = Input.isKeyPressed(KeyCode.SPACE)
                || Input.isKeyPressed(KeyCode.UP);
        boolean down = Input.isKeyPressed(KeyCode.DOWN);
// Sauter = donner une vitesse vers le haut
        if (toucheLeSol && jump) {
            velocite = new Point2D(velocite.getX(), velocite.getY()-200);
            toucheLeSol = false;
        }else if(down && !toucheLeSol){
            velocite=new Point2D(velocite.getX(),velocite.getY()+200);
        }
    }
    public void draw(GraphicsContext context) {
// Corps
        context.setFill(Color.web("#3D77E5"));
        context.fillRect(
                position.getX(), position.getY(),
                taille.getX(), taille.getY());
// Yeux
        double hauteurYeux = taille.getY() / 6.0;
        context.setFill(Color.BLACK);
        context.fillOval(
                position.getX() + taille.getX() * 0.25 - hauteurYeux / 2.0,
                position.getY() + taille.getY() * 0.2,
                hauteurYeux, hauteurYeux);
        context.fillOval(
                position.getX() + taille.getX() * 0.75 - hauteurYeux / 2.0,
                position.getY() + taille.getY() * 0.2,
                hauteurYeux, hauteurYeux);
        context.strokeLine(
                position.getX() + taille.getX() * 0.2,
                position.getY() + taille.getY() * 0.7,
                position.getX() + taille.getX() * 0.8,
                position.getY() + taille.getY() * 0.8);
    }


}
