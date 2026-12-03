package view;

import controller.AudioController;
import controller.GameLoopThread;
import controller.KeyboardController;
import controller.MenuController;
import controller.StoryController;
import controller.TimeController;
import model.Agent;
import model.GameResult;
import model.Part;
import model.ScoreManager;
import model.StoryData;
import model.StoryScene;
import model.Zone;
import model.Zone1BoilerRoom;
import model.Zone3CoreRoom;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.List;

/**
 * Conecta el menú, la partida, las cinemáticas y el historial.
 */
public class MainFrame extends JFrame {

    private JPanel panel1;
    private JPanel hudPanel;
    private JPanel gameContainer;
    private JLabel zoneLabel;
    private JLabel livesLabel;
    private JLabel objectivesLabel;
    private JLabel carryingLabel;
    private JLabel timeLabel;
    private JLabel playerLabel;

    public static final String WELCOME = "WELCOME";
    public static final String INSTRUCTIONS = "INSTRUCTIONS";
    public static final String RANKING = "RANKING";
    public static final String STORY = "STORY";
    public static final String GAME = "GAME";
    public static final String PAUSE = "PAUSE";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final StoryPanel storyPanel = new StoryPanel();
    private final Ranking ranking = new Ranking();
    private final ScoreManager scoreManager = new ScoreManager();
    private final AudioController audio = new AudioController();
    private final PausePanel pausePanel = new PausePanel();
    private String instructionsReturn = WELCOME;
    private GamePanel gamePanel;

    private StoryController story;
    private GameLoopThread gameLoop;
    private String playerName = "Agente";
    private boolean closing;
    private final MenuController menu = new MenuController(this);

    /**
     * Prepara las pantallas y los botones del menú.
     */
    public MainFrame() {
        setTitle("Accidente Nuclear");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setResizable(false);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                requestExit();
            }
        });

        WelcomePanel welcome = new WelcomePanel();
        InstructionsPanel instructions = new InstructionsPanel();

        cards.add(welcome.getPanel1(), WELCOME);
        cards.add(instructions.getMainPanel(), INSTRUCTIONS);
        cards.add(ranking.getMainPanel(), RANKING);
        cards.add(storyPanel, STORY);
        cards.add(panel1, GAME);
        cards.add(pausePanel.getMainPanel(), PAUSE);
        cards.setPreferredSize(new Dimension(1280, 760));

        welcome.getStartButton().addActionListener(e -> askPlayerName());
        welcome.getInstructionsButton().addActionListener(e -> openInstructions(WELCOME));
        welcome.getRankingButton().addActionListener(e -> showScreen(RANKING));
        instructions.getBackButton().addActionListener(e -> showScreen(instructionsReturn));
        ranking.getBackButton().addActionListener(e -> showScreen(WELCOME));
        pausePanel.getContinueButton().addActionListener(e -> resumeGame());
        pausePanel.getInstructionsButton().addActionListener(e -> openInstructions(PAUSE));
        pausePanel.getExitButton().addActionListener(e -> confirmExitGame());
        // WelcomePanel ya configura su botón Salir.
        setContentPane(cards);
        pack();
        setLocationRelativeTo(null);
        showScreen(WELCOME);
        menu.start();
    }

    /**
     * @param name pantalla que se va a mostrar
     */
    public void showScreen(String name) {
        if (RANKING.equals(name)) {
            try {
                List<GameResult> history = scoreManager.loadHistory();
                ranking.showResults(history, scoreManager.getTop3(history));
            } catch (IOException e) {
                ranking.showResults(List.of(), List.of());
                JOptionPane.showMessageDialog(this,
                        "No se pudo leer el historial.\n" + e.getMessage());
            }
        }

        if (WELCOME.equals(name) || RANKING.equals(name)) {
            audio.playMusic("inicio.wav");
        }
        cardLayout.show(cards, name);
        cards.transferFocus();
    }

    /**
     * Avanza la historia
     */
    public void nextStory() {
        if (story != null) {
            story.next();
        }
    }

    /**
     * @param scenes   escenas que se van a mostrar
     * @param onFinish acción al terminar la cinemática
     */
    public void startStory(StoryScene[] scenes, Runnable onFinish) {
        if (story != null) {
            storyPanel.removeKeyListener(story);
        }

        story = new StoryController(storyPanel, scenes, audio);
        story.setOnFinish(onFinish);
        storyPanel.addKeyListener(story);

        showScreen(STORY);
        storyPanel.requestFocusInWindow();
        story.start();
    }

    /**
     * Muestra la derrota y después abre el ranking.
     */
    public void showGameOver() {
        startStory(StoryData.getGameOver(), () -> showScreen(RANKING));
    }

    /**
     * Pide el nombre antes de empezar el intento.
     */
    private void askPlayerName() {
        String name = JOptionPane.showInputDialog(this, "Ingrese su nombre");

        if (name == null) {
            return;
        }

        if (name.isBlank()) {
            JOptionPane.showMessageDialog(this, "Debe ingresar un nombre");
            return;
        }

        playerName = name.strip();
        startStory(StoryData.getIntro(playerName), this::startGame);
    }

    /**
     * Crea un jugador y un hilo nuevos para cada partida.
     */
    public void startGame() {
        if (gameLoop != null) {
            return;
        }

        menu.stop();
        Agent agent = new Agent(620, 460);
        agent.setPlayerName(playerName);

        KeyboardController keyboard = new KeyboardController();
        gamePanel = new GamePanel(agent, new Zone1BoilerRoom());

        audio.playMusic("juego.wav");
        gamePanel.addKeyListener(keyboard);


        gameContainer.removeAll();
        gameContainer.add(gamePanel, BorderLayout.CENTER);
        gameContainer.revalidate();

        showScreen(GAME);
        gamePanel.requestFocusInWindow();


        gameLoop = new GameLoopThread(agent, keyboard, gamePanel, this);
        gameLoop.start();
    }

    /**
     * Guarda el intento antes de mostrar el final o cerrar la ventana.
     *
     * @param result resultado entregado por el hilo del juego
     */
    public void finishGame(GameResult result) {
        gameLoop = null;
        audio.stopMusic();
        menu.start();

        while (true) {
            try {
                scoreManager.saveResult(result);
                break;
            } catch (IOException e) {
                int choice = JOptionPane.showConfirmDialog(this,
                        "No se pudo guardar la partida.\n" + e.getMessage()
                                + "\n¿Reintentar?",
                        "Historial", JOptionPane.YES_NO_OPTION);

                if (choice != JOptionPane.YES_OPTION) {
                    break;
                }
            }
        }

        if (closing) {
            menu.stop();
            dispose();
        } else if (result.isCompleted()) {
            audio.playMusic("final.wav");
            startStory(StoryData.getEnding(playerName), () -> showScreen(RANKING));
        } else {
            showGameOver();
        }
    }

    /**
     * Muestra la pantalla de pausa
     */
    public void showPause() {
        showScreen(PAUSE);
        menu.start();
    }

    /**
     *
     * @return controlador de audio
     */
    public AudioController getAudio() {
        return audio;
    }

    /**
     * Abre la pantalla de instrucciones y recuerda a qué pantalla volver
     *
     * @param returnScreen
     */
    private void openInstructions(String returnScreen) {
        instructionsReturn = returnScreen;
        showScreen(INSTRUCTIONS);
    }

    /**
     * Vuelve al juego desde la pausa
     */
    private void resumeGame() {
        menu.stop();
        showScreen(GAME);
        gamePanel.requestFocusInWindow();
        gameLoop.resumeGame();
    }

    /**
     * Pregunta si quiere salir de la partida sin guardar y,
     * si dice que sí, vuelve al menú principal
     */
    private void confirmExitGame() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Si sales ahora no se guarda tu proceso. \n /¿Estas seguro de que quieres salir? ",
                "Salir", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            gameLoop.abandonGame();
            gameLoop = null;
            showScreen(WELCOME);
        }
    }

    /**
     * Espera el resultado si se cierra la ventana durante la partida.
     */
    private void requestExit() {
        if (gameLoop == null) {
            menu.stop();
            dispose();
        } else {
            closing = true;
            gameLoop.stopLoop();
        }
    }

    /**
     * @param agent jugador actual
     * @param zone  zona actual
     * @param timer reloj de la zona
     */
    public void updateHud(Agent agent, Zone zone, TimeController timer) {
        zoneLabel.setText(zone.getZoneName() + "    (ESC: pausa)");
        playerLabel.setText("Jugador: " + agent.getPlayerName());
        timeLabel.setText("Tiempo: " + timer.getCronTime());

        livesLabel.setText("Vidas: " + agent.getLives());
        livesLabel.setForeground(agent.isHurt() ? Color.RED : Color.BLACK);

        if (zone.isCompleted() && !(zone instanceof Zone3CoreRoom)) {
            objectivesLabel.setText("Nivel completado. Pulsa N para avanzar.");
        } else {
            objectivesLabel.setText(zone.getObjectiveText());
        }

        Part part = agent.getCarriedPart();

        if (part == null) {
            carryingLabel.setText("Llevas: nada");
        } else {
            carryingLabel.setText("Llevas: " + part.getType()
                    + (part.isClean() ? " (limpia)" : " (sucia)"));
        }
    }

    /**
     * Vuelve a la pausa si hay una partida, si no al menú principal
     */
    public void goBack() {
        if (gameLoop != null) {
            showScreen(PAUSE);
        } else {
            showScreen(WELCOME);
        }
    }
}