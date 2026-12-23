# Amblight Core

Compute a lamp color from the RGB samples along the edges of a 16:9 screen.
This standalone Java library works offline. It has no Android, device or network dependencies.

## Try it locally

With JDK 17 or newer, run these commands in the source directory.

```sh
javac -encoding UTF-8 -d out *.java
java -cp out org.amblight.core.MapperTest
java -cp out org.amblight.core.ColorCalibrationTest
java -cp out LightTuningTest
```

## Example

One sample per edge in left, top, right, bottom order. The lamp sits near the left edge.
Coordinates run from 0 to 1 with the origin at the top left.

```java
package org.amblight.core;

class Example {
    public static void main(String[] args) {
        int[] samples = {0xff0000, 0x00ff00, 0x0000ff, 0xffffff};
        float[][] positions = Mapper.pixelPositions(1, 1, 1, 1, false);
        Mapper.Weights w = Mapper.compute(0.2f, 0.5f, positions, Mapper.sigmaFor(4));
        float[] rgb = new float[3];
        Mapper.mix(samples, w, rgb);
        int nearest = ColorCalibration.nearest(w);
        if (nearest >= 0) ColorCalibration.apply(rgb, samples[nearest], 25, 110);
        float brightness = LightTuning.combined(80, 50);
        for (float channel : rgb) System.out.println(Math.round(channel * brightness));
    }
}
```

Recompute weights when the layout or spread changes. Supply one packed RGB value per position in the same order each frame. Use nonnegative sample counts and finite coordinates. Spread ranges from 1 to 10. Sharpness (0–100) blends toward the nearest sample. Saturation (0–150) defaults to 100. Global and per-lamp brightness multiply.

## Türkçe

Ekran kenarlarından alınan renkleri lambanın konumuna göre karıştırır. Örnekte soldaki lamba kırmızıya yaklaşır. Genel parlaklık %80 ve lamba parlaklığı %50 olduğunda sonuç %40 olur. Kütüphane ekran görüntüsü almaz ve cihazlara bağlanmaz.

## License

Amblight Core is available under the [Apache License 2.0](LICENSE).
