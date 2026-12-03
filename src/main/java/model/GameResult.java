package model;

/**
 * Resultado de una partida: nombre del jugador, nivel al que llegó,
 * tiempo jugado y si ganó
 */
public class GameResult {

    private final String playerName;
    private final int levelReached;
    private final int totalSeconds;
    private final boolean completed;


    /**
     * Crea el resultado y revisa que los datos tengan sentido
     *
     * @param playerName   nombre del jugador
     * @param levelReached nivel al que llegó, de 1 a 3
     * @param totalSeconds segundos que jugó
     * @param completed    true si ganó el juego
     */
    public GameResult(String playerName, int levelReached, int totalSeconds,
                      boolean completed) {
        if (playerName == null || playerName.isBlank() || totalSeconds < 0 || levelReached < 1 || levelReached > 3 || (completed && levelReached != 3)) {
            throw new IllegalArgumentException("Invalid game result");
        }

        this.playerName = playerName.replace('\r', ' ').replace('\n', ' ').strip();
        this.levelReached = levelReached;
        this.totalSeconds = totalSeconds;
        this.completed = completed;
    }

    /**
     * @return nombre del jugador
     */
    public String getPlayerName() {
        return playerName;
    }

    /**
     * @return nivel al que llegó
     */
    public int getLevelReached() {
        return levelReached;
    }
    /**
     * @return segundos que jugó
     */
    public int getTotalSeconds() {
        return totalSeconds;
    }
    /**
     * @return true si ganó el juego
     */
    public boolean isCompleted() {
        return completed;
    }
}
