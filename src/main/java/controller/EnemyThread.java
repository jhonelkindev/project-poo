package controller;

import model.Agent;
import model.Enemy;
import model.Zone;

import java.util.List;

/**
 * Hilo que mueve a los enemigos de la zona y revisa si alguno toca al jugador para quitarle vida
 */
public class EnemyThread extends Thread {
    /**
     * Enemigos que se mueven en la zona
     */
    private final List<Enemy> enemies;
    /**
     * \
     * Jugador al que persiguen los enemigos
     */
    private final Agent agent;
    /**
     * Zona donde están los enemigos
     */
    private final Zone zone;
    /**
     * Indica si el hilo debe seguir moviendo a los enemigos
     */
    private boolean running = true;

    /**
     * Crea el hilo con los enemigos, el jugador y la zona
     *
     * @param enemies enemigos de la zona
     * @param agent   jugador de la partida
     * @param zone    zona actual
     */
    public EnemyThread(List<Enemy> enemies, Agent agent, Zone zone) {
        this.enemies = enemies;
        this.agent = agent;
        this.zone = zone;
    }

    /**
     * Mueve a los enemigos cada 16 milisegundos y si uno toca al jugador lo muerde
     */
    @Override
    public void run() {
        try {
            while (!isInterrupted()) {
                synchronized (zone) {
                    if (!running) {
                        return;
                    }

                    for (Enemy enemy : enemies) {
                        enemy.move(agent, zone);
                        enemy.update();

                        if (enemy.isDangerous() && enemy.touches(agent)) {
                            enemy.bite(agent);
                        }
                    }
                }

                Thread.sleep(16);
            }
        } catch (InterruptedException e) {
            interrupt();
        }
    }

    /**
     * Detiene a los enemigos, por ejemplo al pausar o cambiar de zona
     */
    public void stopEnemies() {
        synchronized (zone) {
            running = false;
        }

        interrupt();
    }
}