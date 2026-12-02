package controller;

import com.studiohartman.jamepad.ControllerManager;
import com.studiohartman.jamepad.ControllerState;

/**
 * Clase que lee los botones del gamepad usando la libreria de jamepad
 */
public class GamepadController {
    /**
     * Conecta el juego con el gamepad
     */
    private ControllerManager manager;
    /**
     * Botones presionados en el último momento que se leyo el gamepad
     */
    private ControllerState state;

    /**
     * Preparar la lectura del gamepad, si falla sigue con el teclado
     */
    public void start() {
        try {
            manager = new ControllerManager();
            manager.initSDLGamepad();
            state = manager.getState(0);
        } catch (RuntimeException e) {
            manager = null;
            System.out.println("No se pudo usar el control" + e.getMessage());
        }
    }

    /**
     * Lee como estan los botones en el momento
     */
    public void update() {
        if (manager != null) {
            state = manager.getState(0);
        }
    }


    /**
     * Cierra la lectura del gamepad
     */
    public void stop() {
        if (manager != null) {
            manager.quitSDLGamepad();
            manager = null;
        }
    }

    /**
     * @return true si se mueve hacia arriba con la cruz o la palanca
     */
    public boolean isUp() {
        return state != null && (state.dpadUp || state.leftStickY < -0.5);
    }

    /**
     * @return true si se mueve hacia abajo con la cruz o la palanca
     */
    public boolean isDown() {
        return state != null && (state.dpadDown || state.leftStickY > 0.5);
    }

    /**
     * @return true si se mueve hacia la izquierda con la cruz o la palanca
     */
    public boolean isLeft() {
        return state != null && (state.dpadLeft || state.leftStickX < -0.5);
    }

    /**
     * @return true si se mueve hacia la derecha con la cruz o la palanca
     */
    public boolean isRight() {
        return state != null && (state.dpadRight || state.leftStickX > 0.5);
    }

    /**
     * @return true mientras se mantiene presionado A, igual que la tecla E
     */
    public boolean isAction() {
        return state != null && state.a;
    }

    /**
     * @return true en el momento en que se presiona X para recoger
     */
    public boolean isPickUp() {
        return state != null && state.xJustPressed;
    }

    /**
     * @return true en el momento en que se presiona B para soltar
     */
    public boolean isDrop() {
        return state != null && state.bJustPressed;
    }

    /**
     * @return true en el momento en que se presiona Y para atacar
     */
    public boolean isAttack() {
        return state != null && state.yJustPressed;
    }

    /**
     * @return true en el momento en que se presiona Select para pasar de nivel
     */
    public boolean isNextLevel() {
        return state != null && state.backJustPressed;
    }

    /**
     * @return true en el momento en que se presiona arriba en la cruz en un menu
     */
    public boolean isMenuUp() {
        return state != null && state.dpadUpJustPressed;
    }

    /**
     * @return true en el momento en que se presiona abajo en la cruz en un menu
     */
    public boolean isMenuDown() {
        return state != null && state.dpadDownJustPressed;
    }

    /**
     * @return true en el momento en que se presiona A para entrar a una opcion
     */
    public boolean isAccept() {
        return state != null && state.aJustPressed;
    }

    /**
     * @return true en el momento en que se presiona B para volver
     */
    public boolean isBack() {
        return state != null && state.bJustPressed;
    }

    /**
     * @return true en el momento en que se presiona Start para pausar
     */
    public boolean isPause() {
        return state != null && state.startJustPressed;
    }
}
