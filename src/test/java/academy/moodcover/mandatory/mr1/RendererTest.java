package academy.moodcover.mandatory.mr1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.moodcover.model.AffineParams;
import academy.moodcover.model.ColorPalette;
import academy.moodcover.model.Point;
import academy.moodcover.model.RenderConfig;
import academy.moodcover.model.WeightedVariation;
import academy.moodcover.render.FlameRender;
import academy.moodcover.render.PngWriter;
import academy.moodcover.variation.Handkerchief;
import academy.moodcover.variation.Horseshoe;
import academy.moodcover.variation.Sinusoidal;
import academy.moodcover.variation.Spherical;
import academy.moodcover.variation.Swirl;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Обязательные тесты: однопоточный рендерер. */
@DisplayName("MR1. Рендерер")
class RendererTest {

    private static final double DELTA = 1e-9;

    @Test
    @DisplayName("Аффинное преобразование считается по формуле на известных числах")
    void affineTransformMatchesFormula() {
        // x' = 2*3 + (-1)*4 + 5 = 7
        // y' = 0.5*3 + 3*4 + (-2) = 11.5
        AffineParams affine = new AffineParams(2.0, -1.0, 5.0, 0.5, 3.0, -2.0);
        Point result = affine.applyPoint(new Point(3.0, 4.0));

        assertEquals(7.0, result.x(), DELTA);
        assertEquals(11.5, result.y(), DELTA);
    }

    @Test
    @DisplayName("Каждая нелинейная трансформация даёт посчитанный вручную результат")
    void everyVariationMatchesExpectedPoint() {
        // Точка (0.6, 0.8): r^2 = 0.36 + 0.64 = 1.0, r = 1.0
        Point p = new Point(0.6, 0.8);

        // Sinusoidal: (sin(0.6), sin(0.8))
        Point sinResult = new Sinusoidal().apply(p);
        assertEquals(Math.sin(0.6), sinResult.x(), DELTA);
        assertEquals(Math.sin(0.8), sinResult.y(), DELTA);

        // Spherical на точке (1.0, 2.0), где r^2 = 5.0: (1/5, 2/5) = (0.2, 0.4)
        Point sphResult = new Spherical().apply(new Point(1.0, 2.0));
        assertEquals(0.2, sphResult.x(), DELTA);
        assertEquals(0.4, sphResult.y(), DELTA);

        // Swirl на (0.6, 0.8) при r^2 = 1.0: (x*sin(1) - y*cos(1), x*cos(1) + y*sin(1))
        Point swirlResult = new Swirl().apply(p);
        assertEquals(0.6 * Math.sin(1.0) - 0.8 * Math.cos(1.0), swirlResult.x(), DELTA);
        assertEquals(0.6 * Math.cos(1.0) + 0.8 * Math.sin(1.0), swirlResult.y(), DELTA);

        // Horseshoe на (0.6, 0.8) при r = 1.0: ((0.6 - 0.8)*(0.6 + 0.8)/1, 2*0.6*0.8/1) = (-0.28, 0.96)
        Point horseshoeResult = new Horseshoe().apply(p);
        assertEquals(-0.28, horseshoeResult.x(), DELTA);
        assertEquals(0.96, horseshoeResult.y(), DELTA);

        // Handkerchief на (0.6, 0.8) при r = 1.0: r * (sin(theta + r), cos(theta - r))
        double theta = Math.atan2(0.6, 0.8);
        Point handkerchiefResult = new Handkerchief().apply(p);
        assertEquals(Math.sin(theta + 1.0), handkerchiefResult.x(), DELTA);
        assertEquals(Math.cos(theta - 1.0), handkerchiefResult.y(), DELTA);
    }

    @Test
    @DisplayName("PNG создаётся, не пуст и совпадает по размеру с конфигом")
    void pngIsCreatedWithConfiguredSize(@TempDir Path tempDir) throws IOException {
        Path output = tempDir.resolve("result.png");
        RenderConfig config = createTestConfig(42L, output);

        BufferedImage rendered = new FlameRender(config).generate();
        new PngWriter().write(config.output(), rendered);

        assertTrue(Files.exists(output));
        assertTrue(Files.size(output) > 0);

        BufferedImage readFromDisk = ImageIO.read(output.toFile());
        assertNotNull(readFromDisk);
        assertEquals(config.width(), readFromDisk.getWidth());
        assertEquals(config.height(), readFromDisk.getHeight());
    }

    @Test
    @DisplayName("Одинаковый конфиг, seed и число потоков дают одинаковый результат")
    void sameInputsProduceSameImage(@TempDir Path tempDir) {
        RenderConfig config1 = createTestConfig(12345L, tempDir.resolve("img1.png"));
        RenderConfig config2 = createTestConfig(12345L, tempDir.resolve("img2.png"));

        BufferedImage image1 = new FlameRender(config1).generate();
        BufferedImage image2 = new FlameRender(config2).generate();

        assertTrue(areImagesEqual(image1, image2));
    }

    @Test
    @DisplayName("Разный seed даёт разный результат")
    void differentSeedProducesDifferentImage(@TempDir Path tempDir) {
        RenderConfig config1 = createTestConfig(100L, tempDir.resolve("seed100.png"));
        RenderConfig config2 = createTestConfig(200L, tempDir.resolve("seed200.png"));

        BufferedImage image1 = new FlameRender(config1).generate();
        BufferedImage image2 = new FlameRender(config2).generate();

        assertFalse(areImagesEqual(image1, image2));
    }

    private static RenderConfig createTestConfig(long seed, Path output) {
        List<AffineParams> affines = List.of(
                new AffineParams(0.7, -0.4, 0.0, 0.4, 0.7, 0.0), new AffineParams(0.5, 0.3, 0.3, -0.3, 0.5, -0.2));
        List<WeightedVariation> functions = List.of(
                new WeightedVariation(new Swirl(), 1.0),
                new WeightedVariation(new Horseshoe(), 0.8),
                new WeightedVariation(new Sinusoidal(), 0.5));

        return RenderConfig.builder()
                .width(400)
                .height(300)
                .iterations(2000)
                .seed(seed)
                .threads(1)
                .output(output)
                .palette(ColorPalette.WARM)
                .affineParams(affines)
                .functions(functions)
                .build();
    }

    private static boolean areImagesEqual(BufferedImage first, BufferedImage second) {
        if (first.getWidth() != second.getWidth() || first.getHeight() != second.getHeight()) {
            return false;
        }
        for (int x = 0; x < first.getWidth(); x++) {
            for (int y = 0; y < first.getHeight(); y++) {
                if (first.getRGB(x, y) != second.getRGB(x, y)) {
                    return false;
                }
            }
        }
        return true;
    }
}
