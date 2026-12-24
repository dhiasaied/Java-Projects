package com.devdhia.sortingvisualizer;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class AlgorithmTest {

    private static int[] contents(Playback playback) {
        int[] values = new int[playback.size()];
        for (int i = 0; i < values.length; i++) {
            values[i] = playback.value(i);
        }
        return values;
    }

    @Test
    void everyAlgorithmSortsEveryDataset() {
        Random random = new Random(7);
        for (Algorithm algorithm : Algorithm.values()) {
            for (Dataset dataset : Dataset.values()) {
                for (int size : new int[]{1, 2, 3, 10, 57, 150}) {
                    int[] source = dataset.create(size, random);
                    int[] expected = source.clone();
                    Arrays.sort(expected);
                    Playback playback = new Playback(source, algorithm.record(source));
                    playback.seek(Integer.MAX_VALUE);
                    assertArrayEquals(expected, contents(playback), algorithm + " / " + dataset + " / " + size);
                    assertTrue(playback.isFinished());
                }
            }
        }
    }

    @Test
    void playbackCanBeReversed() {
        int[] source = Dataset.SHUFFLED.create(40, new Random(3));
        for (Algorithm algorithm : Algorithm.values()) {
            Playback playback = new Playback(source, algorithm.record(source));
            playback.seek(playback.length());
            playback.seek(playback.length() / 2);
            playback.seek(0);
            assertArrayEquals(source, contents(playback), algorithm.toString());
            assertEquals(0, playback.comparisons());
            assertEquals(0, playback.moves());
        }
    }

    @Test
    void recordingLeavesTheSourceUntouched() {
        int[] source = {3, 1, 2};
        Algorithm.MERGE.record(source);
        assertArrayEquals(new int[]{3, 1, 2}, source);
    }

    @Test
    void countsMatchKnownFormulas() {
        int[] sorted = {1, 2, 3, 4, 5, 6, 7, 8};
        assertEquals(7, Algorithm.INSERTION.record(sorted).size());
        assertEquals(7, Algorithm.BUBBLE.record(sorted).size());
        assertEquals(28, Algorithm.SELECTION.record(sorted).size());
    }

    @Test
    void seekIsLimitedToTheRun() {
        Playback playback = new Playback(new int[]{2, 1}, List.of(new Step(Step.Kind.SWAP, 0, 1, 0, 0)));
        playback.seek(-5);
        assertEquals(2, playback.value(0));
        playback.seek(99);
        assertEquals(1, playback.value(0));
    }
}
