package academy.moodcover.cli;

import academy.moodcover.Service.RenderConfigService;
import academy.moodcover.config.JsonLoader;
import academy.moodcover.config.ParamConverter;
import academy.moodcover.model.AffineParams;
import academy.moodcover.model.RenderConfig;
import academy.moodcover.model.WeightedVariation;
import academy.moodcover.render.BenchmarkHtmlFormatter;
import academy.moodcover.render.BenchmarkRunner;
import academy.moodcover.render.FlameRender;
import academy.moodcover.render.PngWriter;
import academy.moodcover.valdate.CommonParams;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "mood-cover", mixinStandardHelpOptions = true, description = "Генератор fractal flame")
public class RenderCommand implements Callable<Integer>, CommonParams {

    private static final double NANOS_IN_MILLI = 1_000_000.0;
    private static final int PNG_EXT_LENGTH = 4;

    @Option(names = {"-w", "--width"})
    @Nullable
    private Integer width;

    @Option(names = {"-H", "--height"})
    @Nullable
    private Integer height;

    @Option(names = {"-i", "--iterations"})
    @Nullable
    private Integer iterations;

    @Option(names = {"-o", "--output"})
    @Nullable
    private Path output;

    @Option(names = {"-t", "--threads"})
    @Nullable
    private Integer threads;

    @Option(names = {"-s", "--seed"})
    @Nullable
    private Long seed;

    @Option(names = "--symmetry")
    @Nullable
    private Integer symmetry;

    @Option(names = "--count")
    @Nullable
    private Integer count;

    @Option(names = "--benchmark")
    private boolean benchmark;

    @Option(names = "--benchmark-out", defaultValue = "benchmark.html")
    @Nullable
    private Path benchmarkOutput;

    @Option(names = {"-f", "--functions"})
    @Nullable
    private String functions;

    @Option(names = {"-a", "--affine-params"})
    @Nullable
    private String affineParams;

    @Option(names = {"-c", "--config"})
    @Nullable
    private Path configPath;

    @Option(names = {"-p", "--preset"})
    @Nullable
    private String preset;

    @Option(names = "--palette")
    @Nullable
    private String palette;

    @Override
    public Integer call() {
        RenderConfigService configService = new RenderConfigService(new JsonLoader());
        RenderConfig config = configService.buildConfig(this);

        if (benchmark) {
            BenchmarkRunner runner = new BenchmarkRunner();
            BenchmarkRunner.BenchmarkReport report = runner.run(config);
            System.out.println(report.textTable());
            if (benchmarkOutput != null) {
                new BenchmarkHtmlFormatter().save(benchmarkOutput, config, report);
                System.out.println("HTML-отчёт сохранён в " + benchmarkOutput);
            }
            return CommandLine.ExitCode.OK;
        }

        PngWriter writer = new PngWriter();
        int totalCount = config.count();
        for (int idx = 0; idx < totalCount; idx++) {
            Path targetOutput = resolveBatchOutput(config.output(), idx, totalCount);
            RenderConfig itemConfig = config.withSeedAndOutput(config.seed() + idx, targetOutput);

            long start = System.nanoTime();
            BufferedImage image = new FlameRender(itemConfig).generate();
            double elapsedMs = (System.nanoTime() - start) / NANOS_IN_MILLI;

            writer.write(targetOutput, image);
            System.out.printf(
                    Locale.ROOT,
                    "Изображение успешно сохранено в %s (потоков: %d, время: %.2f мс)%n",
                    targetOutput,
                    itemConfig.threads(),
                    elapsedMs);
        }
        return CommandLine.ExitCode.OK;
    }

    private static Path resolveBatchOutput(Path baseOutput, int index, int totalCount) {
        if (totalCount <= 1) {
            return baseOutput;
        }
        String fileName = baseOutput.getFileName().toString();
        String baseName = fileName.substring(0, fileName.length() - PNG_EXT_LENGTH);
        String numberedName = baseName + "_" + (index + 1) + ".png";
        Path parent = baseOutput.getParent();
        return parent != null ? parent.resolve(numberedName) : Path.of(numberedName);
    }

    public void validate() {
        validateCommon();
    }

    @SuppressWarnings("NullAway")
    @Override
    public Integer width() {
        return width;
    }

    @SuppressWarnings("NullAway")
    @Override
    public Integer height() {
        return height;
    }

    @SuppressWarnings("NullAway")
    @Override
    public Integer iterations() {
        return iterations;
    }

    @SuppressWarnings("NullAway")
    @Override
    public Integer threads() {
        return threads;
    }

    @SuppressWarnings("NullAway")
    @Override
    public Integer symmetry() {
        return symmetry;
    }

    @SuppressWarnings("NullAway")
    @Override
    public Integer count() {
        return count;
    }

    @SuppressWarnings("NullAway")
    @Override
    public String output() {
        return output != null ? output.toString() : null;
    }

    @SuppressWarnings("NullAway")
    @Override
    public String preset() {
        return preset;
    }

    @SuppressWarnings("NullAway")
    @Override
    public String palette() {
        return palette;
    }

    @SuppressWarnings("NullAway")
    @Override
    public List<AffineParams> parsedAffineParams() {
        return ParamConverter.parseAffine(affineParams);
    }

    @SuppressWarnings("NullAway")
    @Override
    public List<WeightedVariation> parsedFunctions() {
        return ParamConverter.parseFunctions(functions);
    }

    @SuppressWarnings("NullAway")
    public Long getSeed() {
        return seed;
    }

    @SuppressWarnings("NullAway")
    public Path getConfigPath() {
        return configPath;
    }
}
