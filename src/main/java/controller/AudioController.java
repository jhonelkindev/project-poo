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
    private Clip typing;
    private String currentMusic;


    /**
     * Parar la musica
     */
    public void stopMusic() {
        if (music != null) {
            music.stop();
            music.close();
            music = null;
            currentMusic = null;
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
        if (fileName.equals(currentMusic)) {
            return;
        }
        stopMusic();
        music = loadClip(fileName);
        currentMusic = fileName;
        if (music != null) {
            lowerVolume(music, -8f);
            music.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    /**
     * Reproduce el tecleo reutilizando un solo clip,
     * asi los clics no se sobreponen
     */
    public void playTyping() {
        if (typing == null) {
            typing = loadClip("tecla.wav");
        }
        if (typing != null) {
            typing.stop();
            typing.setFramePosition(0);
            typing.start();
        }
    }

    /**
     * Baja el volumen de un clip para que la musica
     * no tape los efectos
     *
     * @param clip     sonido al que se le baja el volumen
     * @param decibels cuanto se baja, en negativo
     */
    private void lowerVolume(Clip clip, float decibels) {
        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            gain.setValue(decibels);
        }
    }
}
