package dev.mushroombot.humanize;

import java.util.concurrent.ThreadLocalRandom;

public final class HumanRandom {
    private HumanRandom() {}

    public static int between(int a, int b) {
        int min = Math.min(a, b);
        int max = Math.max(a, b);
        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }

    public static double spread(double amount) {
        return ThreadLocalRandom.current().nextDouble(-amount, amount);
    }

    /** Pause between blocks, with an occasional longer hesitation. */
    public static int blockPause(int min, int max, boolean microPauses) {
        if (microPauses && ThreadLocalRandom.current().nextInt(20) == 0) return between(15, 30);
        return between(min, max);
    }
}
