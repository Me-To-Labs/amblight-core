// SPDX-License-Identifier: Apache-2.0
package org.amblight.core;
import org.amblight.core.*;
import java.util.Arrays;
public class ColorCalibrationTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args) {
    float[] c={12.125f,129,244},before=c.clone();
    ColorCalibration.apply(c,0x123456,0,100);check(Arrays.equals(c,before));
    ColorCalibration.apply(c,0,0,0);check(c[0]==c[1]&&c[1]==c[2]);
    ColorCalibration.apply(c,0xff0000,100,100);check(c[0]==255&&c[1]==0&&c[2]==0);
    check(ColorCalibration.nearest(new Mapper.Weights(new int[0],new float[0]))==-1);
    check(ColorCalibration.nearest(new Mapper.Weights(new int[]{3,6},new float[]{.2f,.8f}))==6);
    for(int i=0;i<256;i++){
      float[] a={i,255-i,2*i%256};ColorCalibration.apply(a,0x53edaa,i,150);
      for(float v:a)check(v>=0&&v<=255);
    }
    System.out.println("Calibration: identity, grayscale, nearest, empty, bounds passed");
 }
}
