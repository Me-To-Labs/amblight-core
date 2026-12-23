// SPDX-License-Identifier: Apache-2.0
package org.amblight.core;

public final class MapperTest {
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }
    public static void main(String[] args) {
        float[][] p = Mapper.pixelPositions(2, 2, 2, 2, false);
        float[][] reversed = Mapper.pixelPositions(2, 2, 2, 2, true);
        for (int i = 0; i < 8; i++) {
            check(p[i][2] == i / 2);
            check(java.util.Arrays.equals(p[i], reversed[i ^ 1]));
        }
        int[] red = new int[8];
        java.util.Arrays.fill(red, 0xff0000);
        float[] rgb = new float[3];
        for (int x = 0; x <= 10; x++) for (int y = 0; y <= 10; y++)
            for (int s = 1; s <= 10; s++) {
                Mapper.Weights w = Mapper.compute(x/10f, y/10f, p, Mapper.sigmaFor(s));
                float sum = 0;
                for (float v : w.w) { check(v >= 0); sum += v; }
                check(Math.abs(sum - 1) < 0.00001);
                Mapper.mix(red, w, rgb);
                check(Math.abs(rgb[0]-255) < .001 && rgb[1] == 0 && rgb[2] == 0);
            }
        Mapper.mix(red, Mapper.compute(0,0,new float[0][],.1f), rgb);
        check(java.util.Arrays.equals(rgb, new float[3]));
        System.out.println("Mapper: reversal, 1210 mixtures and empty input passed");
    }
}
