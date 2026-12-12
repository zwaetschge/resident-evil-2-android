package ch.plum.re2recomp;

import java.util.Arrays;

/** The first eight entries are the original normalized center pairs in LB, RB, LT, RT order. */
final class ShoulderLayout {
    static final int COUNT = 12, MIN = 80, MAX = 150;
    private static final int SIZE_BASE = 8;
    final float[] values;

    ShoulderLayout(float[] saved) {
        values = Arrays.copyOf(saved, COUNT);
        if (saved.length < COUNT) Arrays.fill(values, saved.length, COUNT, -1f);
    }

    int percent(int index) {
        int p = Math.round(values[SIZE_BASE + index]);
        return p >= MIN && p <= MAX ? p : 100;
    }

    void setSize(int index, int p) {
        if (p < MIN || p > MAX) throw new IllegalArgumentException();
        values[SIZE_BASE + index] = p == 100 ? -1 : p;
    }

    void reset() { Arrays.fill(values, -1f); }
}
