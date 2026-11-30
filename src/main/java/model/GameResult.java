package model;

public class GameResult {

    private final String playerName;
    private final int levelReached;
    private final int totalSeconds;
    private final boolean completed;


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

    public String getPlayerName() {
        return playerName;
    }

    public int getLevelReached() {
        return levelReached;
    }
    public int getTotalSeconds() {
        return totalSeconds;
    }
    public boolean isCompleted() {
        return completed;
    }
}
