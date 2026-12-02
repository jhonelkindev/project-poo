package controller;

import com.studiohartman.jamepad.ControllerManager;
import com.studiohartman.jamepad.ControllerState;

public class GamepadController {
    private ControllerManager manager;
    private ControllerState state;

    /**
     * \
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

    public boolean isUp() {
        return state != null && (state.dpadUp || state.leftStickY < -0.5);
    }

    public boolean isDown() {
        return state != null && (state.dpadDown || state.leftStickY > 0.5);
    }

    public boolean isLeft() {
        return state != null && (state.dpadLeft || state.leftStickX < -0.5);
    }

    public boolean isRight() {
        return state != null && (state.dpadRight || state.leftStickX > 0.5);
    }

    public boolean isAction() {
        return state != null && state.a;
    }

    public boolean isPickUp() {
        return state != null && state.xJustPressed;
    }

    public boolean isDrop() {
        return state != null && state.bJustPressed;
    }

    public boolean isAttack() {
        return state != null && state.yJustPressed;
    }

    public boolean isNextLevel() {
        return state != null && state.backJustPressed;
    }

    public boolean isMenuUp() {
        return state != null && state.dpadUpJustPressed;
    }

    public boolean isMenuDown() {
        return state != null && state.dpadDownJustPressed;
    }

    public boolean isAccept() {
        return state != null && state.aJustPressed;
    }

    public boolean isBack() {
        return state != null && state.bJustPressed;
    }

    public boolean isPause() {
        return state != null && state.startJustPressed;
    }
}
