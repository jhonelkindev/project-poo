package model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Guarda las partidas en un archivo de texto y calcula el Top 3 por tiempo. */
public class ScoreManager {

    private final Path historyFile = Path.of("src", "main", "java", "resourses" ,"historial.txt");

    /**
     * Agrega una partida al final del historial.
     *
     * @param result resultado que se va a guardar
     * @throws IOException si no se puede escribir el archivo
     */
    public void saveResult(GameResult result) throws IOException {
        Files.createDirectories(historyFile.getParent());

        String status = result.isCompleted() ? "SI" : "NO";

        String line = result.getLevelReached() + "|"
                + result.getTotalSeconds() + "|"
                + status + "|"
                + result.getPlayerName() + System.lineSeparator();

        Files.writeString(historyFile, line, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    /**
     * Lee las partidas en orden de registro. Omite las filas dañadas.
     *
     * @return lista de partidas, vacía si todavía no hay archivo
     * @throws IOException si no se puede leer el historial
     */
    public List<GameResult> loadHistory() throws IOException {
        List<GameResult> history = new ArrayList<>();
        List<String> lines;

        try {
            lines = Files.readAllLines(historyFile, StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            return history;
        }

        for (String line : lines) {
            String[] fields = line.split("\\|", 4);

            if (fields.length != 4) {
                continue;
            }

            if (!fields[2].equals("SI") && !fields[2].equals("NO")) {
                continue;
            }

            try {
                int level = Integer.parseInt(fields[0]);
                int seconds = Integer.parseInt(fields[1]);
                boolean completed = fields[2].equals("SI");

                history.add(new GameResult(fields[3], level, seconds, completed));
            } catch (IllegalArgumentException e) {
                // Una fila dañada no afecta a las siguientes.
            }
        }

        return history;
    }

    /**
     * Selecciona las victorias más rápidas.
     * Los empates conservan el orden de registro.
     *
     * @param history todas las partidas
     * @return hasta tres victorias ordenadas por tiempo
     */
    public List<GameResult> getTop3(List<GameResult> history) {
        List<GameResult> wins = new ArrayList<>();

        for (GameResult result : history) {
            if (result.isCompleted()) {
                wins.add(result);
            }
        }

        wins.sort(Comparator.comparingInt(GameResult::getTotalSeconds));

        return wins.subList(0, Math.min(3, wins.size()));
    }
}