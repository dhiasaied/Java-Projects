package com.devdhia.focustimer;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;

/** A short two-note signal synthesized in memory, so no audio file is needed. */
final class Chime {

    private static final int RATE = 44_100;

    private Chime() {
    }

    static void play() {
        Thread thread = new Thread(() -> {
            AudioFormat format = new AudioFormat(RATE, 16, 1, true, false);
            try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                line.open(format);
                line.start();
                byte[] sound = render();
                line.write(sound, 0, sound.length);
                line.drain();
            } catch (LineUnavailableException | IllegalArgumentException ex) {
                // No audio output: the visual change is enough.
            }
        }, "chime");
        thread.setDaemon(true);
        thread.start();
    }

    static byte[] render() {
        double[] notes = {659.25, 880};
        int perNote = RATE * 6 / 10;
        byte[] data = new byte[notes.length * perNote * 2];
        for (int i = 0; i < notes.length * perNote; i++) {
            double t = (double) (i % perNote) / RATE;
            double envelope = Math.min(1, t * 200) * Math.exp(-5 * t);
            short sample = (short) (Math.sin(2 * Math.PI * notes[i / perNote] * t) * envelope * 9000);
            data[2 * i] = (byte) sample;
            data[2 * i + 1] = (byte) (sample >> 8);
        }
        return data;
    }
}
