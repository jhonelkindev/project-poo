package view;

import javax.swing.*;

/**
 * Panel donde el jugador escribe su nombre
 */
public class PlayerInputPanel {
    private JPanel mainPanel;
    private JLabel nameLabel;
    private JTextField nameField;

    /**
     * @return panel principal
     */
    public JPanel getMainPanel() {
        return mainPanel;
    }

    /**
     * Obtiene el nombre que escribió el jugador
     *
     * @return nombre del jugador
     */
    public String getPlayerName() {
        return nameField.getText();
    }
}
