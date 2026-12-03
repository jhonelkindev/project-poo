package model;

import java.awt.Rectangle;
import java.awt.Shape;
import java.util.ArrayList;
import java.util.List;

/**
 * Guarda los obstáculos de un nivel y comprueba el contacto con ellos.
 */
public class CollisionMap {
    private List<Shape> obstacles = new ArrayList<>();

    /**
     * Agrega la base de un obstáculo al mapa.
     *
     * @param obstacle Figura que ocupa el obstáculo sobre el piso.
     */
    public void addObstacle(Shape obstacle) {
        obstacles.add(obstacle);
    }

    /**
     * Comprueba si un área toca alguno de los obstáculos del nivel.
     *
     * @param area Rectángulo que se quiere comprobar.
     * @return true si el área toca un obstáculo.
     */
    public boolean intersectsObstacle(Rectangle area) {
        for (Shape obstacle : obstacles) {
            if (obstacle.intersects(area)) {
                return true;
            }
        }

        return false;
    }
}