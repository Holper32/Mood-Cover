package academy.moodcover.mandatory.mr3;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import academy.moodcover.Service.RenderConfigService;
import academy.moodcover.cli.RenderCommand;
import academy.moodcover.config.JsonLoader;
import academy.moodcover.model.RenderConfig;
import academy.moodcover.render.BenchmarkHtmlFormatter;
import academy.moodcover.render.BenchmarkRunner;
import academy.moodcover.render.FlameRender;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

/** Обязательные тесты: многопоточность и benchmark. */
@DisplayName("MR3. Многопоточность и benchmark")
class MultithreadingTest {

    private static final int RGB_MASK = 0x00FFFFFF;

    private final RenderConfigService configService = new RenderConfigService(new JsonLoader());

    private RenderConfig buildConfig(String... args) {
        RenderCommand command = new RenderCommand();
        new CommandLine(command).parseArgs(args);
        return configService.buildConfig(command);
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 4})
    @DisplayName("Рендер на {0} потоках завершается успешно и даёт непустое изображение")
    void multithreadedRenderProducesNonEmptyImage(int threads) {
        RenderConfig config = buildConfig(
                "--width", "320",
                "--height", "180",
                "--iterations", "2000",
                "--threads", String.valueOf(threads));

        BufferedImage image = new FlameRender(config).generate();

        assertThat(image.getWidth()).isEqualTo(320);
        assertThat(image.getHeight()).isEqualTo(180);
        assertThat(hasNonBlackPixels(image)).isTrue();
    }

    @Test
    @DisplayName("Многопоточный рендер не приводит к исключениям конкурентного доступа")
    void noConcurrencyExceptions() {
        RenderConfig config = buildConfig(
                "--width", "400",
                "--height", "300",
                "--iterations", "10000",
                "--threads", "8",
                "--symmetry", "4");

        assertThatCode(() -> new FlameRender(config).generate()).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Одинаковые конфиг, seed и число потоков дают одинаковый результат")
    void resultIsReproducibleForFixedThreadCount() {
        RenderConfig config = buildConfig(
                "--width", "240",
                "--height", "160",
                "--iterations", "3000",
                "--seed", "42",
                "--threads", "4");

        BufferedImage first = new FlameRender(config).generate();
        BufferedImage second = new FlameRender(config).generate();

        assertThat(imagesEqual(first, second)).isTrue();
    }

    @Test
    @DisplayName("Benchmark-отчёт содержит строки для 1, 2, 4 и 8 потоков со временем и speedup")
    void benchmarkReportHasAllThreadCounts(@TempDir Path tempDir) throws IOException {
        Path htmlFile = tempDir.resolve("benchmark.html");
        RenderConfig config = buildConfig(
                "--width", "160",
                "--height", "90",
                "--iterations", "500");
        BenchmarkRunner.BenchmarkReport report = new BenchmarkRunner().run(config);
        new BenchmarkHtmlFormatter().save(htmlFile, config, report);

        assertThat(report.entries())
                .extracting(BenchmarkRunner.BenchmarkEntry::threads)
                .containsExactly(1, 2, 4, 8);

        assertThat(report.entries()).allSatisfy(entry -> {
            assertThat(entry.timeMs()).isPositive();
            assertThat(entry.speedup()).isPositive();
        });

        assertThat(report.textTable())
                .contains("|       1 |")
                .contains("|       2 |")
                .contains("|       4 |")
                .contains("|       8 |")
                .contains("Speedup");

        assertThat(htmlFile).exists();
        assertThat(Files.readString(htmlFile)).contains("MoodCover Benchmark");
    }

    private static boolean hasNonBlackPixels(BufferedImage image) {
        for (int x = 0; x < image.getWidth(); x++) {
            for (int y = 0; y < image.getHeight(); y++) {
                if ((image.getRGB(x, y) & RGB_MASK) != 0) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean imagesEqual(BufferedImage a, BufferedImage b) {
        if (a.getWidth() != b.getWidth() || a.getHeight() != b.getHeight()) {
            return false;
        }
        for (int x = 0; x < a.getWidth(); x++) {
            for (int y = 0; y < a.getHeight(); y++) {
                if (a.getRGB(x, y) != b.getRGB(x, y)) {
                    return false;
                }
            }
        }
        return true;
    }
}
