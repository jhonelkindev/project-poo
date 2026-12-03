package controller;

import model.StoryScene;
import view.StoryPanel;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * Clase para escuchar el evento de presionar ciertas teclas
 * y adelantar el texto que se genere en los paneles
 */
public class StoryController extends KeyAdapter {
    private StoryPanel panel;
    private StoryScene[] scenes;
    private int sceneIndex;
    private int lineIndex;
    private TypewriterThread typer;
    private boolean finished;

    private Runnable onFinish;
    private AudioController audio;

    /**
     * Crea la escena con la vista y el modelo
     *
     * @param panel  parte visual de los paneles
     * @param scenes parte lógica de la obtención de imágenes y texto
     * @param audio  sonido en la escena
     */
    public StoryController(StoryPanel panel, StoryScene[] scenes, AudioController audio) {
        this.panel = panel;
        this.audio = audio;
        this.scenes = scenes;
        this.sceneIndex = 0;
        this.lineIndex = 0;
        this.finished = false;
    }

    /**
     * Inicia la cinemática de manera que si
     * el jugador reinicia o vuelve a jugar
     * empiece desde el inicio
     */
    public void start() {
        finished = false;
        sceneIndex = 0;
        lineIndex = 0;
        showScene();

    }

    /**
     * Crea una línea que extrae las lines de la escena
     * o el guion, crea el hilo con el panel y la línea
     * e inicia el hilo
     */
    private void showLine() {
        String line = scenes[sceneIndex].getLine(lineIndex);
        typer = new TypewriterThread(panel, line, audio);
        typer.start();
    }

    /**
     * Vuelve a la bandera finished true
     * y muestra en la pantalla que se ha acabado la historia
     */
    private void finishStory() {
        finished = true;
        if (onFinish != null) {
            onFinish.run();
        }
    }

    /**
     * Guarda lo que se debe hacer cuando la historia
     * termine, por ejemplo ir al primer nivel
     *
     * @param onFinish acción que se ejecuta al terminar la historia
     */
    public void setOnFinish(Runnable onFinish) {
        this.onFinish = onFinish;
    }

    /**
     * Mete la imagen en el background del panel y muestra
     * la línea en la barrita de información
     */
    private void showScene() {
        panel.setBackgroundImage(scenes[sceneIndex].getImagePath());
        if (scenes[sceneIndex].getSound() != null) {
            audio.playEffect(scenes[sceneIndex].getSound());
        }
        //TODO sonido cuando exista el sonido del tecleo
        showLine();
    }

    /**
     * Método que escucha la tecla de adelantar, que es el espacio o el enter
     *
     * @param e the event to be processed
     */
    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_SPACE || code == KeyEvent.VK_ENTER) {
            next();
        }
    }

    /**
     * Avanza la historia cada vez que el jugador presiona la tecla de adelantar.
     * Si la historia ya terminó, no hace nada. Si el texto todavía se está
     * escribiendo, lo muestra completo de una vez. Si no, pasa a la siguiente
     * línea de la escena; si la escena ya no tiene más líneas, pasa a la
     * siguiente escena, y si ya no hay más escenas, termina la historia.
     */
    public void next() {
        if (finished) {                     //la historia ya terminó
            return;
        }
        if (typer.isTyping()) {             //texto aún escribiéndose
            typer.skip();                   //adelantar todo

        } else {
            lineIndex++;                    //siguiente línea
            if (lineIndex < scenes[sceneIndex].getCountLines()) {
                showLine();                  //mientras todavía haya líneas, mostrar líneas
            } else {
                sceneIndex++;               //siguiente escena
                lineIndex = 0;              //primera línea
                if (sceneIndex < scenes.length) {
                    showScene();            //todavía hay escenas

                } else {
                    finishStory();          //terminar la historia
                }
            }
        }
    }
}
