package academy.moodcover.cli;

import academy.moodcover.Service.RenderConfigService;
import academy.moodcover.config.JsonLoader;
import academy.moodcover.config.ParamConverter;
import academy.moodcover.model.AffineParams;
import academy.moodcover.model.RenderConfig;
import academy.moodcover.model.WeightedVariation;
import academy.moodcover.render.FlameRender;
import academy.moodcover.render.PngWriter;
import academy.moodcover.valdate.CommonParams;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "mood-cover", mixinStandardHelpOptions = true, description = "Генератор fractal flame")
public class RenderCommand implements Callable<Integer>, CommonParams {

    @Option(names = {"-w", "--width"})
    @Nullable
    private Integer width;

    @Option(names = {"-h", "--height"})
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

        BufferedImage image = new FlameRender(config).generate();
        new PngWriter().write(config.output(), image);
        System.out.println("Изображение успешно сохранено в " + config.output());
        return CommandLine.ExitCode.OK;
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
