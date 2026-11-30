package controller;

import javax.swing.Timer;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Controla el tiempo jugado y la cuenta regresiva de una zona. */
public class TimeController implements ActionListener {

    private final Timer timer = new Timer(1000, this);
    private int initialSeconds;
    private long startNanos;
    private long elapsedNanos;

    /** @param initialSeconds segundos disponibles para la zona */
    public TimeController(int initialSeconds) {
        reset(initialSeconds);
    }

    /** @param event evento del timer de Swing */
    @Override
    public synchronized void actionPerformed(ActionEvent event) {
        if (isTimerOver()) {
            stop();
        }
    }

    /** Inicia o reanuda el reloj. */
    public synchronized void start() {
        if (!timer.isRunning() && getSecondsLeft() > 0) {
            startNanos = System.nanoTime();
            timer.start();
        }
    }

    /** Detiene el reloj y conserva el tiempo jugado en la zona. */
    public synchronized void stop() {
        if (timer.isRunning()) {
            elapsedNanos += System.nanoTime() - startNanos;
            timer.stop();
        }
    }

    /** @param seconds tiempo disponible al iniciar la siguiente zona */
    public synchronized void reset(int seconds) {
        timer.stop();
        initialSeconds = Math.max(0, seconds);
        elapsedNanos = 0;
    }

    /** @return segundos jugados en esta zona */
    public synchronized int getSecondsPlayed() {
        long totalNanos = elapsedNanos;

        if (timer.isRunning()) {
            totalNanos += System.nanoTime() - startNanos;
        }

        return (int) Math.min(initialSeconds, totalNanos / 1_000_000_000L);
    }

    /** @return segundos que quedan en la zona */
    public synchronized int getSecondsLeft() {
        return initialSeconds - getSecondsPlayed();
    }

    /** @return true cuando se acaba el tiempo */
    public synchronized boolean isTimerOver() {
        return getSecondsLeft() == 0;
    }

    /** @return tiempo inicial de la zona */
    public synchronized int getInitialSeconds() {
        return initialSeconds;
    }

    /** @return cuenta regresiva en formato MM:SS */
    public synchronized String getCronTime() {
        int remaining = getSecondsLeft();
        return String.format("%02d:%02d", remaining / 60, remaining % 60);
    }
}