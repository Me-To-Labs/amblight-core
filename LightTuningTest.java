// SPDX-License-Identifier: Apache-2.0
import org.amblight.core.LightTuning;
public final class LightTuningTest {
    private static void equal(float want, float got) {
        if (Math.abs(want - got) > 0.0001f) throw new AssertionError(want + " != " + got);
    }
    public static void main(String[] args) {
        equal(0f, LightTuning.combined(0, 100));
        equal(0f, LightTuning.combined(100, 0));
        equal(1f, LightTuning.combined(100, 100));
        equal(0.3f, LightTuning.combined(60, 50));
        equal(1f, LightTuning.combined(500, 120));
        equal(0f, LightTuning.combined(-1, 100));
        if (LightTuning.Profile.saved("ACTION") != LightTuning.Profile.ACTION ||
                LightTuning.Profile.saved("garbage") != null ||
                LightTuning.Profile.saved(null) != null ||
                LightTuning.Profile.values().length != 4) throw new AssertionError("profiles");
        System.out.println("LightTuning: 7 checks passed");
    }
}
