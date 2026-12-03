package model;

import java.awt.*;

/**
 * Clase abstracta para los enemigos del juego
 */
public abstract class Enemy extends Entity {
    protected boolean alive;

    /**
     * Crea un enemigo en una posición del mapa
     *
     * @param x      coordenada horizontal en píxeles
     * @param y      coordenada vertical en píxeles
     * @param width  ancho en píxeles
     * @param height alto en píxeles
     * @param speed  velocidad
     */
    public Enemy(double x, double y, int width, int height, double speed) {
        super(x, y, width, height, speed);
        this.alive = true;
    }

    /**
     * Mueve el enemigo según la posición del jugador
     *
     * @param agent Jugador
     * @param zone  Zona donde se mueve el enemigo
     */
    public abstract void move(Agent agent, Zone zone);


    /**
     * Dibuja al enemigo
     *
     * @param graphics Contexto gráfico de Swing
     */
    public abstract void draw(Graphics graphics);

    /**
     * indica si el enemigo puede hacer daño en ese momento
     *
     * @return true si puede quitar vidas
     */
    public abstract boolean isDangerous();


    /**
     * Reacciona cuando el jugador golpea al enemigo
     */
    public abstract void hit();

    /**
     * Ataca al jugador cuando lo toca
     *
     * @param agent Jugador
     */
    public abstract void bite(Agent agent);

    /**
     * Comprueba si el enemigo está tocando al jugador
     *
     * @param agent Jugador
     * @return true si se tocan
     */
    public boolean touches(Agent agent) {
        return getBounds().intersects(agent.getBounds());
    }

    /**
     * Obtiene el área donde se dibuja el enemigo
     *
     * @return Rectángulo del dibujo
     */
    public Rectangle getSpriteBounds() {
        return new Rectangle(getX(), getY(), width, height);
    }

    /**
     * Indica si el enemigo sigue vivo
     *
     * @return true si está vivo
     */
    public boolean isAlive() {
        return alive;
    }
}