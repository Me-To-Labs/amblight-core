// SPDX-License-Identifier: Apache-2.0
package org.amblight.core;

/** Blend towards the closest TV sample, then scale chroma around luma. */
public final class ColorCalibration {
    private ColorCalibration() {}
    private static float clip(float x){ return Math.min(255f,Math.max(0f,x)); }
    public static void apply(float[] rgb, int closest, int sharpness, int saturation) {
        if(sharpness==0 && saturation==100)return;
        float t=Math.max(0,Math.min(100,sharpness))*.01f;
        float r=rgb[0]+t*(((closest>>>16)&255)-rgb[0]);
        float g=rgb[1]+t*(((closest>>>8)&255)-rgb[1]);
        float b=rgb[2]+t*((closest&255)-rgb[2]);
        float luma=.2126f*r+.7152f*g+.0722f*b;
        float chroma=Math.min(150,Math.max(0,saturation))*.01f;
        rgb[0]=clip(luma+(r-luma)*chroma);
        rgb[1]=clip(luma+(g-luma)*chroma);
        rgb[2]=clip(luma+(b-luma)*chroma);
    }
    public static int nearest(Mapper.Weights weights) {
        int best=-1;
        for(int i=0;i<weights.w.length;i++)if(best<0 || weights.w[i]>weights.w[best])best=i;
        return best<0?-1:weights.idx[best];
    }
}
