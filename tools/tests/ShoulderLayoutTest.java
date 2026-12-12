package ch.plum.re2recomp;

import java.util.Arrays;

public class ShoulderLayoutTest {
    public static void main(String[] args) {
        float[] old = {.2f,.3f,.8f,.3f,.2f,.1f,.8f,.1f};
        ShoulderLayout draft = new ShoulderLayout(old);
        for (int i = 0; i < 4; i++) {
            assert draft.percent(i) == 100;
            draft.setSize(i, 80 + i * 20);
        }
        assert Arrays.equals(old, Arrays.copyOf(draft.values, 8));
        ShoulderLayout saved = new ShoulderLayout(draft.values);
        draft.reset();
        for (int i = 0; i < 4; i++) {
            assert saved.percent(i) == 80 + i * 20;
            assert draft.percent(i) == 100;
        }
        for (float v : draft.values) assert v == -1;
        saved.setSize(0, 150);
        assert saved.percent(0) == 150;
        saved.setSize(0, 100);
        assert saved.values[8] == -1;
        for (int invalid : new int[]{70,160}) {
            try { saved.setSize(0, invalid); throw new AssertionError(); }
            catch (IllegalArgumentException expected) { }
        }
    }
}
