package view;

import controller.GameLoopThread;
import controller.KeyboardController;
import controller.StoryController;
import controller.TimeController;
import model.Agent;
import model.Part;
import model.StoryData;
import model.StoryScene;
import model.Zone;
import model.Zone1BoilerRoom;

import javax.swing.*;
import java.awt.*;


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

    /**
     * Nombres de las pantallas que aparecen en el juego
     */
    public static final String WELCOME = "WELCOME";
    public static final String INSTRUCTIONS = "INSTRUCTIONES";
    public static final String RANKING = "RANKING";
    public static final String STORY = "STORY";
    public static final String GAME = "GAME";

    private CardLayout cardLayout = new CardLayout();
    private JPanel cards = new JPanel(cardLayout);
    private StoryPanel storyPanel = new StoryPanel();
    private StoryController story;
    private GameLoopThread gameLoop;
    private String playerName;

    /**
     * Muestra una pantalla del juego
     *
     * @param name nombre de la carta
     *
     */
    public void showScreen(String name) {
        cardLayout.show(cards, name);
    }

    /**
     * Muestra los paneles de la historia y cuando
     * el jugador termina lo lleva a un nivel
     *
     * @param scenes   paneles de historia
     * @param onFinish que hace cuando se acaba la historia
     */
    public void startStory(StoryScene[] scenes, Runnable onFinish) {
        if (story != null) {
            storyPanel.removeKeyListener(story);
        }
        story = new StoryController(storyPanel, scenes);
        story.setOnFinish(onFinish);
        storyPanel.addKeyListener(story);

        showScreen(STORY);
        storyPanel.requestFocusInWindow();
        story.start();
    }

    /**
     * Muestra el gameover y vuelve al menu principal
     */
    public void showGameOver() {
        startStory(StoryData.getGameOver(), () -> showScreen(WELCOME));
    }

    /**
     * Pide el nombre del jugador y empieza la historia
     */
    private void askPlayerName() {
        playerName = JOptionPane.showInputDialog(this, "Ingrese su nombre");

        if (playerName != null && !playerName.isEmpty()) {
            startStory(StoryData.getIntro(), () -> startGame());
        } else {
            JOptionPane.showMessageDialog(this, "Debe ingresar un nombre");
        }
    }

    public void startGame() {
        Agent agent = new Agent(620, 460);
        agent.setPlayerName(playerName);
        Zone initialZone = new Zone1BoilerRoom();

        KeyboardController keyboard = new KeyboardController();
        GamePanel gamePanel = new GamePanel(agent, initialZone);
        gamePanel.addKeyListener(keyboard);

        gameContainer.removeAll();
        gameContainer.add(gamePanel, BorderLayout.CENTER);

        showScreen(GAME);
        gamePanel.requestFocusInWindow();

        gameLoop = new GameLoopThread(agent, keyboard, gamePanel, this);
        gameLoop.start();
    }


    public MainFrame() {
        setTitle("Accidente Nuclear");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        WelcomePanel welcome = new WelcomePanel();
        InstructionsPanel instructions = new InstructionsPanel();
        Ranking ranking = new Ranking();

        cards.add(welcome.getPanel1(), WELCOME);
        cards.add(instructions.getMainPanel(), INSTRUCTIONS);
        cards.add(ranking.getMainPanel(), RANKING);
        cards.add(storyPanel, STORY);
        cards.add(panel1, GAME);
        cards.setPreferredSize(new Dimension(1280, 760));

        welcome.getStartButton().addActionListener(e -> askPlayerName());
        welcome.getInstructionsButton().addActionListener(e -> showScreen(INSTRUCTIONS));
        welcome.getRankingButton().addActionListener(e -> showScreen(RANKING));
        welcome.getExitButton().addActionListener(e -> System.exit(0));
        instructions.getBackButton().addActionListener(e -> showScreen(WELCOME));
        ranking.getBackButton().addActionListener(e -> showScreen(WELCOME));

        setContentPane(cards);
        pack();
        setLocationRelativeTo(null);
        showScreen(WELCOME);
    }


    /**
     * Actualiza los textos de la barra superior con los datos del juego
     *
     * @param agent jugador
     * @param zone  zona actual
     */
    public void updateHud(Agent agent, Zone zone, TimeController timer) {
        zoneLabel.setText(zone.getZoneName());
        livesLabel.setText("Vidas: " + agent.getLives());
        objectivesLabel.setText(zone.getObjectiveText());
        timeLabel.setText("Tiempo: " + timer.getCronTime());
        zoneLabel.setText(zone.getZoneName());
        playerLabel.setText("Jugador: " + agent.getPlayerName());

        if (agent.isHurt()) {
            livesLabel.setForeground(Color.RED);
        } else {
            livesLabel.setForeground(Color.BLACK);
        }

        Part part = agent.getCarriedPart();
        if (part == null) {
            carryingLabel.setText("Llevas: nada");
        } else if (part.isClean()) {
            carryingLabel.setText("Llevas: " + part.getType() + " (limpia)");
        } else {
            carryingLabel.setText("Llevas: " + part.getType() + " (sucia)");
        }
    }
}
