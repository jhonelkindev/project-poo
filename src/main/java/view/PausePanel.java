package view;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

/**
 * Pantalla de pausa: permite seguir jugando, ir a las instrucciones o
 * volver al inicio.
 *
 * @author Mariana Ocampo
 * @version 1.0
 */
public class PausePanel {
    private JPanel mainPanel;
    private JButton continueButton;
    private JButton instructionsButton;
    private JButton exitButton;
    private JLabel titleLabel;

    /**
     * Pone el titulo y las imagenes de los botones
     */
    public PausePanel() {
        
        titleLabel.setText("PAUSA");
        titleLabel.setFont(new Font("Monospaced", Font.BOLD, 48));
        titleLabel.setForeground(new Color(182, 242, 91));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        configureButton(continueButton, "btn_seguir_hover.png");
        configureButton(instructionsButton, "btn_instrucciones_pausa_hover.png");
        configureButton(exitButton, "btn_salir_pausa_hover.png");
    }

    private void configureButton(JButton button, String fileName) {
        String path = "/menus/botones_pausa/" + fileName;
        URL imageURL = getClass().getResource(path);

        if (imageURL != null) {
            ImageIcon icon = new ImageIcon(imageURL);
            button.setIcon(icon);

            Dimension size = new Dimension(icon.getIconWidth(), icon.getIconHeight());
            button.setPreferredSize(size);
            button.setMinimumSize(size);
        } else {
            System.out.println("No se encontró " + path);
        }
        button.setText("");
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
    }

    /**
     *
     * @return panel principal de pausa
     */
    public JPanel getMainPanel() {
        return mainPanel;
    }

    /**
     *
     * @return boton de continuar
     */
    public JButton getContinueButton() {
        return continueButton;
    }

    /**
     *
     * @return boton de instrucciones
     */
    public JButton getInstructionsButton() {
        return instructionsButton;
    }

    /**
     *
     * @return boton de salida al menu principal
     */
    public JButton getExitButton() {
        return exitButton;
    }

    private void createUIComponents() {
        mainPanel = new PanelImage("/menus/fondo_pausa.png");
    }
}
