package controller;

import model.Agent;
import model.GameResult;
import model.Zone;
import model.Zone1BoilerRoom;
import model.Zone2EngineRoom;
import model.Zone3CoreRoom;
import view.GamePanel;
import view.MainFrame;

import javax.swing.*;

/**
 * Actualiza la partida y entrega su resultado cuando termina.
 */
public class GameLoopThread extends Thread {

    private static final int SECONDS_PER_LEVEL = 300;

    private final Agent agent;
    private final KeyboardController keyboard;
    private final GamePanel gamePanel;
    private final MainFrame mainFrame;
    private final TimeController timer = new TimeController(SECONDS_PER_LEVEL);
    private final GamepadController gamepad = new GamepadController();
    private volatile boolean paused;
    private volatile boolean abandoned;

    private EnemyThread enemyThread;
    private int currentLevel = 1;
    private int previousLevelSeconds;
    private int lastLives;

    /**
     * Prepara el hilo de una nueva partida.
     *
     * @param agent     jugador de este intento
     * @param keyboard  controles del teclado
     * @param gamePanel panel de la zona actual
     * @param mainFrame ventana que recibe el resultado
     */
    public GameLoopThread(Agent agent, KeyboardController keyboard,
                          GamePanel gamePanel, MainFrame mainFrame) {
        this.agent = agent;
        this.keyboard = keyboard;
        this.gamePanel = gamePanel;
        this.mainFrame = mainFrame;
    }

    /**
     * Ejecuta el juego hasta ganar, perder o cerrar la ventana.
     */
    @Override
    public void run() {
        boolean completed = false;

        try {
            startEnemies(gamePanel.getCurrentZone());
            timer.start();
            gamepad.start();
            lastLives = agent.getLives();
            while (!isInterrupted()) {
                if (keyboard.consumePause() || gamepad.isPause()) {
                    pauseGame();
                }
                Zone zone = gamePanel.getCurrentZone();

                synchronized (zone) {
                    if (agent.getLives() <= 0 || timer.isTimerOver()) {
                        break;
                    }

                    update(zone);
                    if (agent.getLives() < lastLives) {
                        mainFrame.getAudio().playEffect("golpe.wav");
                    }
                    lastLives = agent.getLives();
                    boolean nextLevelPressed =
                            keyboard.consumeNextLevel() || gamepad.isNextLevel();

                    if (agent.getLives() <= 0 || timer.isTimerOver()) {
                        break;
                    }

                    if (zone.isCompleted()) {
                        timer.stop();

                        if (zone instanceof Zone3CoreRoom) {
                            completed = true;
                            break;
                        }
                    }

                    // Salto de prueba: N en el teclado o Start en el control.
                    if (nextLevelPressed) {
                        if (zone instanceof Zone1BoilerRoom) {
                            changeZone(new Zone2EngineRoom(), 200, 370);
                        } else if (zone instanceof Zone2EngineRoom) {
                            changeZone(new Zone3CoreRoom(), 260, 430);
                        } else if (zone instanceof Zone3CoreRoom) {
                            completed = true;
                            break;
                        }
                    }
                }

                gamePanel.repaint();

                SwingUtilities.invokeLater(() ->
                        mainFrame.updateHud(agent, gamePanel.getCurrentZone(), timer));

                Thread.sleep(16);
            }

        } catch (InterruptedException e) {
            interrupt();
        } finally {
            timer.stop();
            stopEnemies();
            gamepad.stop();
        }
        if (abandoned) {
            return;
        }
        int totalSeconds = previousLevelSeconds + timer.getSecondsPlayed();

        GameResult result = new GameResult(
                agent.getPlayerName(), currentLevel, totalSeconds, completed);

        SwingUtilities.invokeLater(() -> mainFrame.finishGame(result));
    }

    /**
     * Aplica el movimiento y las acciones del teclado o del control.
     *
     * @param zone zona donde se encuentra el jugador
     */
    private void update(Zone zone) {
        int dx = 0;
        int dy = 0;

        gamepad.update();

        if (keyboard.isUp() || gamepad.isUp()) dy--;
        if (keyboard.isDown() || gamepad.isDown()) dy++;
        if (keyboard.isLeft() || gamepad.isLeft()) dx--;
        if (keyboard.isRight() || gamepad.isRight()) dx++;

        agent.move(dx, dy, zone);

        if (keyboard.consumePickUp() || gamepad.isPickUp()) {
            zone.pickUp(agent);
        }

        if (keyboard.consumeDrop() || gamepad.isDrop()) {
            zone.drop(agent);
        }

        if (keyboard.isAction() || gamepad.isAction()) {
            zone.action(agent);
        }

        if ((keyboard.consumeAttack() || gamepad.isAttack()) && !agent.isAttacking()) {
            agent.startAttack();
            zone.attack(agent);
        }

        agent.update();
        zone.update(agent);
    }
    // TODO sonido: cuando exista golpe.wav, agregar el atributo
    // private int lastLives; (con lastLives = agent.getLives(); antes del while)
    // y descomentar:
    // if (agent.getLives() < lastLives) {
    //     mainFrame.getAudio().playEffect("golpe.wav");
    // }
    // lastLives = agent.getLives();

    /**
     * Guarda el tiempo jugado y prepara la siguiente zona.
     *
     * @param nextZone zona a la que entra el jugador
     * @param x        posicion horizontal de entrada
     * @param y        posicion vertical de entrada
     */
    private void changeZone(Zone nextZone, int x, int y) {
        previousLevelSeconds += timer.getSecondsPlayed();

        stopEnemies();
        agent.dropPart();
        agent.setPosition(x, y);
        gamePanel.setCurrentZone(nextZone);

        currentLevel++;
        startEnemies(nextZone);

        timer.reset(SECONDS_PER_LEVEL);
        timer.start();
    }

    /**
     * Inicia el hilo de enemigos si la zona tiene enemigos.
     *
     * @param zone zona que se va a jugar
     */
    private void startEnemies(Zone zone) {
        if (!zone.getEnemies().isEmpty()) {
            enemyThread = new EnemyThread(zone.getEnemies(), agent, zone);
            enemyThread.start();
        }
    }

    /**
     * Detiene el hilo de enemigos de la zona actual.
     */
    private void stopEnemies() {
        if (enemyThread != null) {
            enemyThread.stopEnemies();
            enemyThread = null;
        }
    }

    /**
     * Interrumpe el hilo para registrar el intento al cerrar la ventana.
     */
    public void stopLoop() {
        interrupt();
    }

    /**
     * Termina la partida de forma exabrupta sin guardar cambios
     */
    public void abandonGame() {
        abandoned = true;
        interrupt();
    }

    /**
     * Sigue el juego donde se quedó
     */
    public void resumeGame() {
        keyboard.releaseAll();
        startEnemies(gamePanel.getCurrentZone());
        timer.start();
        paused = false;
    }

    /**
     * Congela el juego y deja al enemigo y al reloj suspendidos y espera hasta que el jugador siga
     */
    private void pauseGame() throws InterruptedException {
        paused = true;
        timer.stop();
        stopEnemies();
        gamepad.stop();
        SwingUtilities.invokeLater(() -> mainFrame.showPause());

        while (paused) {
            Thread.sleep(16);
        }
        gamepad.start();
    }
}