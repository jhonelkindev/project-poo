package view;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

/**
 * Panel que dibuja una imagen de fondo, se usa en los menús
 */
public class PanelImage extends JPanel {

    private Image image;

    /**
     * Carga la imagen del fondo
     *
     * @param route ruta de la imagen
     */
    public PanelImage(String route) {

        URL imageURL = getClass().getResource(route);
        if (imageURL != null) {
            image = new ImageIcon(imageURL).getImage();
        }else {
            JOptionPane.showMessageDialog(null, "No se encontro el route");
        }

    }

    /**
     * Dibuja la imagen ocupando todo el panel
     *
     * @param g pincel para dibujar
     */
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (image != null) {
            g.drawImage(image, 0, 0,getWidth(),getHeight(), this);
        }
    }
}