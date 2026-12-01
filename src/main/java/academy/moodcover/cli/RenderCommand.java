package academy.moodcover.cli;

import academy.moodcover.Service.RenderConfigService;
import academy.moodcover.config.JsonLoader;
import academy.moodcover.model.RenderConfig;
import academy.moodcover.render.FlameRender;
import academy.moodcover.render.PngWriter;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.concurrent.Callable;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "mood-cover", mixinStandardHelpOptions = true, description = "Генератор fractal flame")
public class RenderCommand implements Callable<Integer> {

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
        validate();
        RenderConfigService configService = new RenderConfigService(new JsonLoader());
        RenderConfig config = configService.buildConfig(this);

        BufferedImage image = new FlameRender(config).generate();
        new PngWriter().write(config.output(), image);
        return CommandLine.ExitCode.OK;
    }

    public void validate() {}

    public Integer getWidth() {
        return width;
    }

    public Integer getHeight() {
        return height;
    }

    public Integer getIterations() {
        return iterations;
    }

    public Path getOutput() {
        return output;
    }

    public Integer getThreads() {
        return threads;
    }

    public Long getSeed() {
        return seed;
    }

    public String getFunctions() {
        return functions;
    }

    public String getAffineParams() {
        return affineParams;
    }

    public Path getConfigPath() {
        return configPath;
    }

    public String getPreset() {
        return preset;
    }

    public String getPalette() {
        return palette;
    }
}
