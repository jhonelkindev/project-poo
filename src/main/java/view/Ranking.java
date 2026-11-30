package view;

import model.GameResult;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.net.URL;
import java.util.List;

/** Muestra las tres victorias mas rapidas y el historial de todos los intentos. */
public class Ranking {

    private JPanel mainPanel;
    private JLabel topTitleLabel;
    private JLabel historyTitleLabel;
    private JScrollPane topScrollPane;
    private JScrollPane historyScrollPane;
    private JTable topTable;
    private JTable historyTable;
    private JButton backButton;

    private DefaultTableModel topModel;
    private DefaultTableModel historyModel;

    /** Prepara las tablas y el boton Volver del formulario. */
    public Ranking() {
        mainPanel.setPreferredSize(new Dimension(1280, 720));

        configureTitle(topTitleLabel, "TOP 3", 18);
        configureTitle(historyTitleLabel, "TODOS LOS JUGADORES", 16);

        topModel = configureTable(topTable, topScrollPane, false);
        historyModel = configureTable(historyTable, historyScrollPane, true);
        configureButton();

        mainPanel.setLayout(new LayoutManager() {
            @Override
            public void addLayoutComponent(String name, Component component) {}

            @Override
            public void removeLayoutComponent(Component component) {}

            @Override
            public Dimension preferredLayoutSize(Container parent) {
                return new Dimension(1280, 720);
            }

            @Override
            public Dimension minimumLayoutSize(Container parent) {
                return new Dimension(1024, 687);
            }

            @Override
            public void layoutContainer(Container parent) {
                place(topTitleLabel, 91, 215, 214, 19);
                place(topScrollPane, 53, 255, 305, 118);
                place(historyTitleLabel, 700, 181, 254, 23);
                place(historyScrollPane, 700, 208, 254, 158);
                place(backButton, 440, 623, 144, 48);
            }
        });
    }

    /** Crea el panel de fondo vinculado a Ranking.form. */
    private void createUIComponents() {
        mainPanel = new PanelImage("/menus/puntajes.png");
    }

    /** Ubica un componente usando las proporciones del fondo original. */
    private void place(Component component, int x, int y, int width, int height) {
        double scaleX = mainPanel.getWidth() / 1024.0;
        double scaleY = mainPanel.getHeight() / 687.0;

        component.setBounds(
                (int) (x * scaleX), (int) (y * scaleY),
                (int) (width * scaleX), (int) (height * scaleY));
    }

    /** Configura el texto y la letra de un titulo. */
    private void configureTitle(JLabel label, String text, int size) {
        label.setText(text);
        label.setFont(new Font("Monospaced", Font.BOLD, size));
        label.setForeground(new Color(182, 242, 91));
        label.setHorizontalAlignment(SwingConstants.CENTER);
    }

    /**
     * @param table tabla del formulario
     * @param scroll panel de desplazamiento
     * @param history indica si es la tabla del historial
     * @return modelo de filas de solo lectura
     */
    private DefaultTableModel configureTable(JTable table, JScrollPane scroll,
                                             boolean history) {
        String[] columns = history
                ? new String[]{"Jugador", "Nivel", "Tiempo", "¿Pasó?"}
                : new String[]{"Pos.", "Jugador", "Tiempo"};

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table.setModel(model);
        table.setFont(new Font("Monospaced", Font.BOLD, history ? 13 : 15));
        table.setForeground(new Color(226, 239, 229));
        table.setBackground(new Color(17, 27, 35));
        table.setRowHeight(26);
        table.setShowGrid(false);
        table.setFocusable(false);
        table.setRowSelectionAllowed(false);

        table.getTableHeader().setFont(new Font("Monospaced", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(32, 47, 56));
        table.getTableHeader().setForeground(new Color(182, 242, 91));
        table.getTableHeader().setReorderingAllowed(false);

        Color[] medals = {
                new Color(255, 215, 80),
                new Color(205, 214, 223),
                new Color(205, 145, 95)
        };

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable source, Object value, boolean selected,
                    boolean focus, int row, int column) {

                super.getTableCellRendererComponent(source, value, false, false, row, column);

                setForeground(!history && row < medals.length
                        ? medals[row] : source.getForeground());

                setHorizontalAlignment(column == (history ? 0 : 1) ? LEFT : CENTER);
                setToolTipText(value == null ? null : value.toString());
                return this;
            }
        });

        int[] widths = history
                ? new int[]{122, 44, 65, 60}
                : new int[]{45, 185, 100};

        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(history
                ? ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED
                : ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(26);

        return model;
    }

    /** Configura la imagen y el aspecto del boton Volver. */
    private void configureButton() {
        URL url = getClass().getResource(
                "/menus/instrucciones_botones/btn_volver_hover.png");

        if (url != null) {
            backButton.setIcon(new ImageIcon(url));
            backButton.setText("");
        } else {
            backButton.setText("VOLVER");
            backButton.setForeground(new Color(182, 242, 91));
        }

        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.setOpaque(false);
        backButton.setMargin(new Insets(0, 0, 0, 0));
        backButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /**
     * Refresca las tablas al abrir la pantalla.
     *
     * @param history intentos en orden de registro
     * @param topResults hasta tres victorias ordenadas por tiempo
     */
    public void showResults(List<GameResult> history, List<GameResult> topResults) {
        historyModel.setRowCount(0);
        topModel.setRowCount(0);

        for (GameResult result : history) {
            historyModel.addRow(new Object[]{
                    result.getPlayerName(),
                    result.getLevelReached(),
                    formatTime(result.getTotalSeconds()),
                    result.isCompleted() ? "Sí" : "No"
            });
        }

        int position = 1;

        for (GameResult result : topResults) {
            topModel.addRow(new Object[]{
                    position,
                    result.getPlayerName(),
                    formatTime(result.getTotalSeconds())
            });
            position++;
        }
    }

    /** @return tiempo de la partida en formato MM:SS */
    private String formatTime(int seconds) {
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }

    /** @return panel principal del formulario */
    public JPanel getMainPanel() {
        return mainPanel;
    }

    /** @return boton para volver al menu */
    public JButton getBackButton() {
        return backButton;
    }

    /** @param args argumentos para probar la pantalla con el historial real */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame window = new MainFrame();
            window.showScreen(MainFrame.RANKING);
            window.setVisible(true);
        });
    }
}