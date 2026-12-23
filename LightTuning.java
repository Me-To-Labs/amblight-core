// SPDX-License-Identifier: Apache-2.0
package org.amblight.core;

/** Pure, bounded controls shared by the UI and the streaming engine. */
public final class LightTuning {
    private LightTuning() {}
    public enum Profile {
        CINEMA("Sinema",4,5,40),
        ACTION("Aksiyon",10,3,60),
        GAME("Oyun",10,2,60),
        NATURAL("Doğal",6,4,50);

        public final String label;
        public final int response, spread, fps;

        Profile(String label, int response, int spread, int fps) {
            this.label = label;
            this.response = response;
            this.spread = spread;
            this.fps = fps;
        }

        public static Profile saved(String key) {
            if (key != null) for (Profile p : values()) if (p.name().equals(key)) return p;
            return null;
        }
    }
    public static int percent(int value) { return Math.max(0, Math.min(100, value)); }
    public static float combined(int global, int lamp) {
        return (percent(global) * percent(lamp)) / 10000f;
    }
}
