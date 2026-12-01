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
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "mood-cover", mixinStandardHelpOptions = true, description = "Генератор fractal flame")
public class RenderCommand implements Callable<Integer>, CommonParams {

    @Option(names = {"-w", "--width"})
    private Integer width;

    @Option(names = {"-h", "--height"})
    private Integer height;

    @Option(names = {"-i", "--iterations"})
    private Integer iterations;

    @Option(names = {"-o", "--output"})
    private Path output;

    @Option(names = {"-t", "--threads"})
    private Integer threads;

    @Option(names = {"-s", "--seed"})
    private Long seed;

    @Option(names = {"-f", "--functions"})
    private String functions;

    @Option(names = {"-a", "--affine-params"})
    private String affineParams;

    @Option(names = {"-c", "--config"})
    private Path configPath;

    @Option(names = {"-p", "--preset"})
    private String preset;

    @Option(names = "--palette")
    private String palette;

    @Override
    public Integer call() {
        RenderConfigService configService = new RenderConfigService(new JsonLoader());
        RenderConfig config = configService.buildConfig(this);

        BufferedImage image = new FlameRender(config).generate();
        new PngWriter().write(config.output(), image);
        return CommandLine.ExitCode.OK;
    }

    public void validate() {
        validateCommon();
    }

    @Override
    public Integer width() {
        return width;
    }

    @Override
    public Integer height() {
        return height;
    }

    @Override
    public Integer iterations() {
        return iterations;
    }

    @Override
    public Integer threads() {
        return threads;
    }

    @Override
    public String output() {
        return output != null ? output.toString() : null;
    }

    @Override
    public String preset() {
        return preset;
    }

    @Override
    public String palette() {
        return palette;
    }

    @Override
    public List<AffineParams> parsedAffineParams() {
        return ParamConverter.parseAffine(affineParams);
    }

    @Override
    public List<WeightedVariation> parsedFunctions() {
        return ParamConverter.parseFunctions(functions);
    }

    public Long getSeed() {
        return seed;
    }

    public Path getConfigPath() {
        return configPath;
    }
}
