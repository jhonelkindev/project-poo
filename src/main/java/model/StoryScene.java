package model;

/**
 * Clase que guarda la lógica de las escenas,
 * guarda las líneas y la dirección en donde están los recursos
 * visuales de la escena.
 *
 * @author Mariana Ocampo
 * @version 1.0
 */
public class StoryScene {
    private String[] lines;
    private String imagePath;
    private String sound;

    /**
     * Crear una escena de la historia
     *
     * @param imagePath ruta de la imagen
     * @param lines     número de líneas que van en la barra de información
     *
     */
    public StoryScene(String imagePath, String[] lines) {
        this.imagePath = imagePath;
        this.lines = lines;

    }

    /**
     * Crear una escena pero con sonido
     *
     * @param imagePath ruta de la imagen
     * @param lines     número de líneas que van en la barra de información
     * @param sound     nombre del archivo .wav
     */
    public StoryScene(String imagePath, String[] lines, String sound) {
        this(imagePath, lines);
        this.sound = sound;
    }

    /**
     *
     * @return la ruta de la imagen
     */
    public String getImagePath() {
        return imagePath;
    }

    /**
     *
     * @return la cantidad de líneas que hay en el guion
     */
    public int getCountLines() {
        return lines.length;
    }

    /**
     *
     * @param index posición de la línea en la barra de información
     * @return el texto de esa línea
     */
    public String getLine(int index) {
        return lines[index];
    }

    /**
     *
     * @return nombre del sonido de la escena o null si no hay
     */
    public String getSound() {
        return sound;
    }
}
