package model;

import java.awt.*;

/**
 * Clase abstracta que representa un objeto interactivo dentro del juego
 * Define la posición, área de colisión y estado de recolección
 */
public abstract class GameObject {
    protected int x;
    protected int y;
    protected int widht;
    protected int height;
    protected boolean collected;

    /**
     * Construye un objeto del juego con una posición y tamaño determinados
     *
     * @param x      Coordenada horizontal en píxeles
     * @param y      Coordenada vertical en píxeles
     * @param widht  Ancho del objeto en píxeles
     * @param height Alto del objeto en píxeles
     */
    public GameObject(int x, int y, int widht, int height, boolean collected) {
        this.x = x;
        this.y = y;
        this.widht = widht;
        this.height = height;
        this.collected = false;
    }

    /**
     * Obtiene el rectángulo de colisión del objeto para detectar contacto con el jugador
     *
     * @return Rectángulo con la posición y dimensiones actuales del proyecto
     */
    public Rectangle getBounds() {
        return new Rectangle(x, y, widht, height);
    }

    /**
     * Aplica el efecto sobre el agente cuando recoge el objeto
     *
     * @param agent jugador que interactúa con el objeto
     */
    public abstract void applyEffect(Agent agent);


    /**
     * Dibuja la representación visual del objeto en el lienzo del juego
     *
     * @param graphics Contexto gráfico de Swing utilizado para dibujar
     */
    public abstract void draw(Graphics graphics);

    /**
     * Obtiene la coordenada X del objeto
     *
     * @return Posición horizontal en píxeles
     */
    public int getX() {
        return x;
    }

    /**
     * Obtiene la coordenada Y del objeto
     *
     * @return Posición vertical en píxeles
     */
    public int getY() {
        return y;
    }

    /**
     * Obtiene el ancho del objeto
     *
     * @return ancho en píxeles
     */
    public int getWidht() {
        return widht;
    }

    /**
     * Obtiene el alto del objeto
     *
     * @return alto en píxeles
     */
    public int getHeight() {
        return height;
    }

    /**
     * Indica si el objeto ya fue recogido por el jugador
     *
     * @return true si ya fue recogido, false en caso contrario
     */
    public boolean isCollected() {
        return collected;
    }

    /**
     * Actualiza el estado de recolección del objeto;
     *
     * @param collected Nuevo estado de recolección
     */
    public void setCollected(boolean collected) {
        this.collected = collected;
    }
}
