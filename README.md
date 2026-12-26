![Amblight Core — a screen with cyan and sunset edge lighting](docs/cover.jpg)

# Amblight Core

**Turn the colors at the edges of a screen into RGB values for lamps around it.** Move a lamp toward the upper left and it follows nearby samples from both the top and left edges. You control how far the blend reaches.

**Java 17+** · No runtime dependencies · Offline · Apache-2.0

[Download the 0.1.0 JAR](https://github.com/Me-To-Labs/amblight-core/raw/refs/heads/main/downloads/amblight-core-0.1.0.jar) · [SHA-256](downloads/SHA256SUMS) · [Download the offline demo](https://github.com/Me-To-Labs/amblight-core/raw/refs/heads/main/docs/index.html) · [Türkçe](#türkçe)

## See the mapping

![A lamp moves around a sunset. Nearby edge samples brighten as the RGB output changes.](docs/preview.gif)

Save [index.html](docs/index.html) and open it in a browser with JavaScript enabled. Drag the lamp, use the arrow keys or press **Auto move**. The bright dots show which of 28 samples carry the most weight. Try setting saturation to zero, then move the lamp again. The brightness changes while the output stays gray.

The demo uses a JavaScript implementation of the mapping on synthetic scenes. The library accepts colors from your own source. It does not capture the screen, discover devices, or send anything over the network.

## First lamp in under a minute

Download the JAR and [Example.java](examples/Example.java) into the same folder. With a JDK installed, run this command.

```sh
java --class-path amblight-core-0.1.0.jar Example.java
```

Expected output is `660000`, a dim red. The sample nearest the lamp is red, and the two brightness controls multiply to 40%.

For a Gradle project, put the JAR in the module's `libs` directory and add this Kotlin DSL dependency.

```kotlin
dependencies {
    implementation(files("libs/amblight-core-0.1.0.jar"))
}
```

## Map a frame

```java
import org.amblight.core.Mapper;

// Once per layout. One sample per edge, one lamp to the left.
float[][] edges = Mapper.pixelPositions(1, 1, 1, 1, false);
Mapper.Weights lamp = Mapper.compute(0.2f, 0.5f, edges, Mapper.sigmaFor(4));
float[] rgb = new float[3];

// For every frame, pass packed 0xRRGGBB colors in the same order.
int[] frame = {0xff0000, 0x00ff00, 0x0000ff, 0xffffff};
Mapper.mix(frame, lamp, rgb);
```

Use the viewer's perspective on a 16:9 wall. The top left is (0, 0) and the bottom right is (1, 1). The screen spans x = 0.28–0.72 and y = 0.26–0.70. Supply nonnegative sample counts and finite coordinates.

| Edge | Default sample order |
| --- | --- |
| Left | Bottom to top |
| Top | Left to right |
| Right | Top to bottom |
| Bottom | Right to left |

Set `reverse` to true to reverse each edge independently of the other edges' positions in the list. Use zero samples on an unused edge. Provide one color per sample. Cache one weight set per lamp and recompute when its position, spread or the edge layout changes.

| Control | Range | Effect |
| --- | --- | --- |
| Spread | 1–10 | Higher values blend more distant samples |
| Sharpness | 0–100 | Moves the blend toward the nearest sample |
| Saturation | 0–150 | 0 gives grayscale, 100 preserves chroma |
| Global and lamp brightness | 0–100 each | The two gains multiply |

[Example.java](examples/Example.java) shows how to add calibration and brightness. The library uses weighted RGB averages. It does not model the physical output of a particular LED.

## Build and verify

From the repository root on macOS or Linux, run `sh build.sh` with JDK 21. The script builds Java 17 bytecode, runs the mapping, calibration and brightness tests, then checks the example against the packaged JAR. The result is in `dist/`. To verify the downloaded binary, run `cd downloads && sha256sum -c SHA256SUMS` on Linux.

## Türkçe

Amblight Core, ekranın kenarlarındaki renklerden her lambanın konumuna göre bir RGB değeri hesaplar. [Demoyu indir](https://github.com/Me-To-Labs/amblight-core/raw/refs/heads/main/docs/index.html) ve JavaScript destekleyen bir tarayıcıda aç. Halkayı sürükle veya **Oynat** düğmesine bas. Yayılımı artırınca daha uzaktaki renkler de karışıma girer. Keskinliği artırınca en yakın örnek baskınlaşır.

Bu paket bir Java kütüphanesidir. TV uygulaması, ekran yakalama ve cihaz eşleştirme içermez. Demo İngilizce ve Türkçe çalışır.

## License

[Apache License 2.0](LICENSE). Independent project with no hardware vendor affiliation.
