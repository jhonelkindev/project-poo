package model;

import java.awt.*;

/**
 * Clase abstracta para todo lo que se mueve en el juego, como el jugador, los enemigos  o los proyectiles
 */
public abstract class Entity {
    /**
     * Posicion horizontal
     */
    protected double x;
    /**
     * Posicion vertical
     */
    protected double y;
    /**
     * Ancho del sprite
     */
    protected int width;
    /**
     * Alto del sprite
     */
    protected int height;
    /**
     * Pixeles que avanza en cada fotograma
     */
    protected double speed;

    /**
     * Crea la entidad con su posicion tamaño y velocidad
     *
     * @param x      posicion horizontal
     * @param y      posicion vertical
     * @param width  ancho del sprite
     * @param height alto del sprite
     * @param speed  velocidad de movimiento
     */
    public Entity(double x, double y, int width, int height, double speed) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
    }

    /**
     * Actualiza la entidad en cada fotograma, cada clase hija decide que hace
     */
    public abstract void update();


    /**
     * Obtiene el area que ocupan los pies
     *
     * @return Rectangulo de los pies en la posicion actual.
     */
    public Rectangle getBounds() {
        return getBoundsAt(x, y);
    }

    /**
     * Obtiene el área que ocupara la entidad en otra posicon, sirve para revisar si se puede mover antes de moverse
     *
     * @param nextX posicion horizontal a revisar
     * @param nextY posicion vertical a revisar
     * @return rectangulo de la entidad en esa posicion
     */
    public Rectangle getBoundsAt(double nextX, double nextY) {
        int footHeight = height / 3;

        return new Rectangle(
                (int) nextX,
                (int) (nextY + height - footHeight),
                width,
                footHeight
        );
    }

    /**
     * @return posicion horizontal
     */
    public int getX() {
        return (int) x;

    }

    /**
     * @param x nueva posicon en horizontal
     */
    public void setX(double x) {
        this.x = x;
    }

    /**
     * @return posicion vertical
     */
    public int getY() {
        return (int) y;
    }

    /**
     * @param y nueva posicion vertical
     */
    public void setY(double y) {
        this.y = y;
    }

    /**
     * @return ancho del sprite
     */
    public int getWidth() {
        return width;
    }

    /**
     * @param width nuevo ancho
     */
    public void setWidth(int width) {
        this.width = width;
    }

    /**
     * @return alto de sptite
     */
    public int getHeight() {
        return height;
    }

    /**
     * @param height nuevo alto
     */
    public void setHeight(int height) {
        this.height = height;
    }

    /**
     * @return velocidad de movimieto
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * @param speed nueva velocidad
     */
    public void setSpeed(double speed) {
        this.speed = speed;
    }
}
