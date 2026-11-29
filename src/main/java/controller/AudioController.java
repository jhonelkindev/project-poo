package controller;

import javax.sound.sampled.*;
import java.io.IOException;
import java.net.URL;

/**
 * Reproduce los sonidos de fondo
 */
public class AudioController {
    private static final String SOUNDS = "/sounds/";
    private Clip music;


    /**
     * Parar la musica
     */
    public void stopMusic() {
        if (music != null) {
            music.stop();
            music.close();
            music = null;
        }

    }

    /**
     * Carga un archivo de sonido, si algo malo sucede
     * con el archivo se atrapa con las excepciones
     * que estan en el metodo
     *
     * @param fileName nombre del .wav
     * @return el sonido o null cuando no se pudo
     * agarrarlo
     */
    private Clip loadClip(String fileName) {
        URL url = getClass().getResource(SOUNDS + fileName);
        if (url == null) {
            System.out.println("No se pudo encontrar el sonido: " + SOUNDS + fileName);
            return null;
        }
        try {
            AudioInputStream stream = AudioSystem.getAudioInputStream(url);
            Clip clip = AudioSystem.getClip();
            clip.open(stream);
            return clip;
        } catch (UnsupportedAudioFileException e) {
            System.err.println("El archivo no es un .wav valido: " + fileName);
        } catch (IOException e) {
            System.err.println("Error al abrir el archivo: " + fileName);
        } catch (LineUnavailableException e) {
            System.err.println("No se puede utilizar una salida de audio correctamente");

        }
        return null;
    }

    /**
     * Reproduce un sonido solo una vez, como el
     * disparo
     *
     * @param fileName nombre del archivo .wav
     */
    public void playEffect(String fileName) {
        Clip effect = loadClip(fileName);
        if (effect != null) {
            effect.addLineListener((event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    effect.close();
                }
            }
            ));
            effect.start();
        }


    }

    /**
     * Reproduce una cancion indefinidamente, como por ejemplo
     * la cancion de fondo en los niveles
     *
     * @param fileName nombre del archivo .wav
     */
    public void playMusic(String fileName) {
        stopMusic();
        music = loadClip(fileName);
        if (music != null) {
            music.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }
}
