package controller;

import view.MainFrame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;


/**
 * Clase que permite manejar los menús con el gamepad
 */
public class MenuController implements ActionListener {
    private MainFrame mainFrame;
    private GamepadController gamepad = new GamepadController();
    private Timer timer = new Timer(30, this);
    private JButton selected;

    /**
     * Crea el controlador del menú
     *
     * @param mainFrame ventana principal
     */
    public MenuController(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
    }

    /**
     * Empieza a leer el gamepad en los menús
     */
    public void start() {
        if (timer.isRunning()) {
            return;
        }
        gamepad.start();
        timer.start();
    }

    /**
     * Deja de leer el gamepad en los menús
     */
    public void stop() {
        timer.stop();
        gamepad.stop();
    }

    /**
     * Revisa los botones del gamepad
     *
     * @param e evento del timer
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        gamepad.update();
        Component focused = mainFrame.getFocusOwner();

        if (focused == null) {
            return;
        }

        showSelected(focused);

        if (gamepad.isMenuDown()) focused.transferFocus();
        if (gamepad.isMenuUp()) focused.transferFocusBackward();
        if (gamepad.isBack()) mainFrame.goBack();

        if (gamepad.isAccept()) {
            if (focused instanceof JButton) {
                ((JButton) focused).doClick();
            } else {
                mainFrame.nextStory();
            }
        }
    }

    /**
     * Pone el borde al botón seleccionado
     *
     * @param focused componente seleccionado
     */
    private void showSelected(Component focused) {
        if (selected != null) {
            selected.setBorderPainted(false);
        }

        if (focused instanceof JButton) {
            selected = (JButton) focused;
            selected.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
            selected.setBorderPainted(true);
        }
    }
}
