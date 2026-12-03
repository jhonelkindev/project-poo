package controller;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;


/**
 * Clase que escucha las teclas del jugador durante la partida y guarda cuáles están presionadas
 */
public class KeyboardController extends KeyAdapter {
    /**
     * Direcciones en las que se mueve el jugador
     */
    private boolean up;
    private boolean down;
    private boolean left;
    private boolean right;
    /**
     * Indica si se presionó N para pasar de nivel
     */
    private boolean nextLevel;
    /**
     * Indica si N sigue presionada, para no pasar varios niveles
     */
    private boolean nextLevelHeld;
    /**
     * Indica si E está presionada
     */
    private boolean action;
    /**
     * Indica si presionó F para recoger
     */
    private boolean pickUp;
    /**
     * Indica si presionó Q para soltar
     */
    private boolean drop;
    /**
     * Indica si F sigue presionada
     */
    private boolean pickUpHeld;
    /**
     * Indica si Q sigue presionada
     */
    private boolean dropHeld;
    /**
     * Indica si presionó espacio para atacar
     */
    private boolean attack;
    /**
     * Indica si el espacio sigue presionado
     */
    private boolean attackHeld;
    /**
     * Indica si se presionó ESC para pausar
     */
    private boolean pause;

    /**
     * Guarda la tecla que el jugador presionó
     *
     * @param e evento de la tecla presionada
     */
    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) up = true;
        if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) left = true;
        if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) down = true;
        if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) right = true;

        if (code == KeyEvent.VK_N && !nextLevelHeld) {
            nextLevel = true;
            nextLevelHeld = true;
        }

        if (code == KeyEvent.VK_E) {
            action = true;
        }

        if (code == KeyEvent.VK_F && !pickUpHeld) {
            pickUp = true;
            pickUpHeld = true;
        }

        if (code == KeyEvent.VK_Q && !dropHeld) {
            drop = true;
            dropHeld = true;
        }
        if (code == KeyEvent.VK_ESCAPE) {
            pause = true;
        }
        if (code == KeyEvent.VK_SPACE && !attackHeld) {
            attack = true;
            attackHeld = true;
        }
    }

    /**
     * Marca como suelta la tecla que el jugador dejó de presionar
     *
     * @param e evento de la tecla soltada
     */
    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) up = false;
        if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) left = false;
        if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) down = false;
        if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) right = false;

        if (code == KeyEvent.VK_N) {
            nextLevelHeld = false;
        }

        if (code == KeyEvent.VK_E) {
            action = false;
        }

        if (code == KeyEvent.VK_F) {
            pickUpHeld = false;
        }

        if (code == KeyEvent.VK_Q) {
            dropHeld = false;
        }


        if (code == KeyEvent.VK_SPACE) {
            attackHeld = false;
        }
    }

    /**
     * @return true mientras W o la flecha de arriba estén presionadas
     */
    public boolean isUp() {
        return up;
    }

    /**
     * @return true mientras S o la flecha de abajo estén presionadas
     */
    public boolean isDown() {
        return down;
    }

    /**
     * @return true mientras A o la flecha de izquierda estén presionadas
     */
    public boolean isLeft() {
        return left;
    }

    /**
     * @return true mientras D o la flecha derecha estén presionadas
     */
    public boolean isRight() {
        return right;
    }


    /**
     * Indica si se presionó N para pasar de nivel
     *
     * @return true el fotograma donde se presionó
     */
    public boolean consumeNextLevel() {
        boolean pressed = nextLevel;
        nextLevel = false;
        return pressed;
    }

    /**
     * @return true mientras E esté presionada
     */
    public boolean isAction() {
        return action;
    }

    /**
     * Indica si se presionó F para recoger
     *
     * @return true en el fotograma donde se presionó
     */
    public boolean consumePickUp() {
        boolean pressed = pickUp;
        pickUp = false;
        return pressed;
    }


    /**
     * Indica si se presionó Q para soltar
     *
     * @return true en el fotograma donde se presionó
     */
    public boolean consumeDrop() {
        boolean pressed = drop;
        drop = false;
        return pressed;
    }

    /**
     * Indica si se presionó la tecla de espacio para atacar
     *
     * @return true en el fotograma donde se presionó
     */
    public boolean consumeAttack() {
        boolean pressed = attack;
        attack = false;
        return pressed;
    }

    /**
     * Indica si se presionó ESC para pausar
     *
     * @return true en el fotograma donde se presionó
     */
    public boolean consumePause() {
        boolean pressed = pause;
        pause = false;
        return pressed;
    }

    /**
     * Suelta todas las teclas de movimiento y acción, se usa al volver de la pausa
     */
    public void releaseAll() {
        up = false;
        down = false;
        left = false;
        right = false;
        action = false;
    }
}
