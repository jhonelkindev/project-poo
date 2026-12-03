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
     * Pone el título y las imágenes de los botones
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

    /**
     * Pone la imagen del botón y le quita el borde
     *
     * @param button   botón que se configura
     * @param fileName nombre de la imagen
     */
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
     * @return botón de continuar
     */
    public JButton getContinueButton() {
        return continueButton;
    }

    /**
     *
     * @return botón de instrucciones
     */
    public JButton getInstructionsButton() {
        return instructionsButton;
    }

    /**
     *
     * @return botón de salida al menú principal
     */
    public JButton getExitButton() {
        return exitButton;
    }

    /**
     * Crea el panel de fondo desde el formulario de IntelliJ
     */
    private void createUIComponents() {
        mainPanel = new PanelImage("/menus/fondo_pausa.png");
    }
}
