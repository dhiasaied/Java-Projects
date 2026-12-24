package com.devdhia.morsetrainer;

import java.util.List;
import java.util.function.DoubleConsumer;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;

/** Synthesizes the tone on a background thread. Edges are softened to avoid clicks. */
public class Sounder {

    static final int RATE = 44_100;
    private static final int RAMP = RATE / 200;

    private volatile Thread player;
    private volatile boolean keyDown;

    /**
     * Plays a message.
     *
     * @param onProgress receives the elapsed time in dots
     * @param onEnd      called once, with true when no audio output was available
     */
    public void play(List<Morse.Signal> signals, double dotMillis, int frequency, DoubleConsumer onProgress,
                     java.util.function.Consumer<Boolean> onEnd) {
        stop();
        byte[] sound = render(signals, dotMillis, frequency);
        Thread thread = new Thread(() -> {
            boolean silent = false;
            try (SourceDataLine line = open()) {
                int chunk = RATE / 50 * 2;
                for (int at = 0; at < sound.length && player == Thread.currentThread(); at += chunk) {
                    line.write(sound, at, Math.min(chunk, sound.length - at));
                    onProgress.accept(line.getLongFramePosition() * 1000.0 / RATE / dotMillis);
                }
                if (player == Thread.currentThread()) {
                    line.drain();
                } else {
                    line.flush();
                }
            } catch (LineUnavailableException | IllegalArgumentException ex) {
                silent = true;
            }
            if (player == Thread.currentThread()) {
                player = null;
                onEnd.accept(silent);
            }
        }, "morse-player");
        thread.setDaemon(true);
        player = thread;
        thread.start();
    }

    public boolean isPlaying() {
        return player != null;
    }

    public void stop() {
        player = null;
    }

    /** Starts a continuous tone that lasts until {@link #keyUp()}. */
    public void keyDown(int frequency) {
        if (keyDown) {
            return;
        }
        keyDown = true;
        Thread thread = new Thread(() -> {
            try (SourceDataLine line = open()) {
                byte[] chunk = new byte[RATE / 100 * 2];
                long sample = 0;
                double level = 0;
                while (keyDown || level > 0) {
                    for (int i = 0; i < chunk.length; i += 2, sample++) {
                        level = Math.max(0, Math.min(1, level + (keyDown ? 1.0 : -1.0) / RAMP));
                        put(chunk, i, Math.sin(2 * Math.PI * frequency * sample / RATE) * level);
                    }
                    line.write(chunk, 0, chunk.length);
                }
                line.drain();
            } catch (LineUnavailableException | IllegalArgumentException ex) {
                // Keying still works without sound.
            }
        }, "morse-key");
        thread.setDaemon(true);
        thread.start();
    }

    public void keyUp() {
        keyDown = false;
    }

    static byte[] render(List<Morse.Signal> signals, double dotMillis, int frequency) {
        double perDot = dotMillis * RATE / 1000;
        int units = signals.stream().mapToInt(Morse.Signal::units).sum();
        byte[] data = new byte[(int) Math.round(units * perDot) * 2];
        int start = 0;
        for (Morse.Signal signal : signals) {
            int end = start + signal.units();
            int from = (int) Math.round(start * perDot);
            int to = Math.min(data.length / 2, (int) Math.round(end * perDot));
            if (signal.on()) {
                for (int i = from; i < to; i++) {
                    double level = Math.min(1, Math.min(i - from, to - 1 - i) / (double) RAMP);
                    put(data, i * 2, Math.sin(2 * Math.PI * frequency * (i - from) / RATE) * level);
                }
            }
            start = end;
        }
        return data;
    }

    private static void put(byte[] data, int at, double value) {
        short sample = (short) (value * 9000);
        data[at] = (byte) sample;
        data[at + 1] = (byte) (sample >> 8);
    }

    private static SourceDataLine open() throws LineUnavailableException {
        AudioFormat format = new AudioFormat(RATE, 16, 1, true, false);
        SourceDataLine line = AudioSystem.getSourceDataLine(format);
        line.open(format, RATE / 10 * 2);
        line.start();
        return line;
    }
}
