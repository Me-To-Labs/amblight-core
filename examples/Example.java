// SPDX-License-Identifier: Apache-2.0
import org.amblight.core.ColorCalibration;
import org.amblight.core.LightTuning;
import org.amblight.core.Mapper;

public final class Example {
    public static void main(String[] args) {
        // Reuse the weights while the screen layout and lamp stay fixed.
        float[][] edges = Mapper.pixelPositions(1, 1, 1, 1, false);
        Mapper.Weights w = Mapper.compute(0.2f, 0.5f, edges, Mapper.sigmaFor(4));
        int[] samples = {0xff0000, 0x00ff00, 0x0000ff, 0xffffff};
        float[] rgb = new float[3];
        Mapper.mix(samples, w, rgb);
        int nearest = ColorCalibration.nearest(w);
        if (nearest >= 0) ColorCalibration.apply(rgb, samples[nearest], 25, 110);
        float gain = LightTuning.combined(80, 50);
        for (float channel : rgb) System.out.printf("%02X", Math.round(channel * gain));
        System.out.println();
    }
}
