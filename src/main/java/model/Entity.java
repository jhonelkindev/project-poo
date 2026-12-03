package model;

import java.awt.*;

/**
 * Clase abstracta para todo lo que se mueve en el juego, como el jugador, los enemigos  o los proyectiles
 */
public abstract class Entity {
    /**
     * Posición horizontal
     */
    protected double x;
    /**
     * Posición vertical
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
     * Píxeles que avanza en cada fotograma
     */
    protected double speed;

    /**
     * Crea la entidad con su posición tamaño y velocidad
     *
     * @param x      posición horizontal
     * @param y      posición vertical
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
     * Actualiza la entidad en cada fotograma, cada clase hija decide qué hace
     */
    public abstract void update();


    /**
     * Obtiene el área que ocupan los pies
     *
     * @return Rectángulo de los pies en la posición actual.
     */
    public Rectangle getBounds() {
        return getBoundsAt(x, y);
    }

    /**
     * Obtiene el área que ocupara la entidad en otra posición, sirve para revisar si se puede mover antes de moverse
     *
     * @param nextX posición horizontal a revisar
     * @param nextY posición vertical a revisar
     * @return rectángulo de la entidad en esa posición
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
     * @return posición horizontal
     */
    public int getX() {
        return (int) x;

    }

    /**
     * @param x nueva posición en horizontal
     */
    public void setX(double x) {
        this.x = x;
    }

    /**
     * @return posición vertical
     */
    public int getY() {
        return (int) y;
    }

    /**
     * @param y nueva posición vertical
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
     * @return alto de sprite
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
     * @return velocidad de movimiento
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
