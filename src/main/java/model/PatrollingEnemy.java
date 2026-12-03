package model;

import java.awt.Rectangle;

/**
 * Enemigo que camina por la zona. Patrulla en una dirección al azar
 * y persigue al jugador cuando está cerca. Si muerde o lo golpean, huye un rato
 */
public abstract class PatrollingEnemy extends Enemy {
    private int dirX;
    private int dirY;
    private int framesToTurn;
    private boolean fleeing;
    private long fleeEndTime;

    /**
     * Crea el enemigo y le escoge una dirección al azar
     *
     * @param x      posición horizontal inicial
     * @param y      posición vertical inicial
     * @param width  ancho
     * @param height alto
     */
    protected PatrollingEnemy(double x, double y, int width, int height) {
        super(x, y, width, height, 0.8);
        chooseRandomDirection();
    }

    /**
     * Persigue al jugador si está a menos de 180 píxeles, si no camina
     * en una dirección al azar. Si está huyendo se aleja del jugador
     *
     * @param agent jugador
     * @param zone  zona actual
     */
    @Override
    public void move(Agent agent, Zone zone) {
        if (!alive) {
            return;
        }

        int goX;
        int goY;
        double currentSpeed;

        if (fleeing || distanceTo(agent) < 180) {
            goX = directionTo(getX(), agent.getX());
            goY = directionTo(getY(), agent.getY() + agent.getHeight() - height);
            currentSpeed = 1.2;

            if (fleeing) {
                goX = -goX;
                goY = -goY;
                currentSpeed = 1.6;
            }
        } else {
            framesToTurn--;

            if (framesToTurn <= 0) {
                chooseRandomDirection();
            }

            goX = dirX;
            goY = dirY;
            currentSpeed = speed;
        }

        // Se revisa cada eje por separado para poder pasar junto a las máquinas.
        double nextX = x + goX * 0.85 * currentSpeed;
        double nextY = y + goY * 0.45 * currentSpeed;

        boolean canMoveX = canGo(zone, nextX, y);
        if (canMoveX) {
            x = nextX;
        }

        boolean canMoveY = canGo(zone, x, nextY);
        if (canMoveY) {
            y = nextY;
        }

        if (!canMoveX && !canMoveY) {
            chooseRandomDirection();
        }

        boolean moved = (canMoveX && goX != 0) || (canMoveY && goY != 0);
        updateImage(goX, goY, moved);
    }

    /**
     * Revisa si el enemigo puede moverse a esa posición sin salirse
     * del piso ni chocar con una máquina
     *
     * @param zone  zona actual
     * @param nextX posición horizontal a revisar
     * @param nextY posición vertical a revisar
     * @return true si se puede mover
     */
    private boolean canGo(Zone zone, double nextX, double nextY) {
        Rectangle body = new Rectangle((int) nextX, (int) nextY, width, height);

        return zone.canMoveTo(getBoundsAt(nextX, nextY))
                && zone.getFloorArea().contains(body);
    }

    /**
     * Escoge una dirección al azar y cuántos fotogramas caminar hacia ella
     */
    private void chooseRandomDirection() {
        dirX = (int) (Math.random() * 3) - 1;
        dirY = (int) (Math.random() * 3) - 1;
        framesToTurn = 60 + (int) (Math.random() * 120);
    }

    /**
     * Calcula hacia donde moverse para llegar a un punto
     *
     * @param from posición actual
     * @param to   posición a la que quiere llegar
     * @return 1, -1 o 0 si ya está cerca
     */
    private int directionTo(int from, int to) {
        if (to > from + 2) {
            return 1;
        }

        if (to < from - 2) {
            return -1;
        }

        return 0;
    }

    /**
     * @param agent jugador
     * @return distancia entre el centro del enemigo y el del jugador
     */
    private double distanceTo(Agent agent) {
        Rectangle player = agent.getBounds();
        Rectangle enemy = getBounds();

        return Math.hypot(
                player.getCenterX() - enemy.getCenterX(),
                player.getCenterY() - enemy.getCenterY()
        );
    }

    /**
     * Cambia la imagen según la dirección, cada enemigo decide la suya
     *
     * @param goX   dirección horizontal
     * @param goY   dirección vertical
     * @param moved indica si se movió
     */
    protected abstract void updateImage(int goX, int goY, boolean moved);

    /**
     * Revisa si ya se acabó el tiempo de huir
     */
    @Override
    public void update() {
        if (fleeing && System.currentTimeMillis() >= fleeEndTime) {
            fleeing = false;
        }
    }

    /**
     * Le quita una vida al jugador y huye un momento
     *
     * @param agent jugador mordido
     */
    @Override
    public void bite(Agent agent) {
        agent.loseLife();
        flee(1500);
    }

    /**
     * Al golpearlo tiene la mitad de probabilidad de morir,
     * si no muere huye 4 segundos
     */
    @Override
    public void hit() {
        if (Math.random() < 0.5) {
            alive = false;
        } else {
            flee(4000);
        }
    }

    /**
     * Hace que el enemigo huya del jugador
     *
     * @param millis milisegundos que dura huyendo
     */
    public void flee(int millis) {
        fleeing = true;
        fleeEndTime = System.currentTimeMillis() + millis;
    }

    /**
     * @return true si está vivo y no está huyendo
     */
    @Override
    public boolean isDangerous() {
        return alive && !fleeing;
    }
}