package academy.moodcover.Service;

import academy.moodcover.cli.RenderCommand;
import academy.moodcover.config.JsonDto;
import academy.moodcover.config.JsonLoader;
import academy.moodcover.model.AffineParams;
import academy.moodcover.model.ColorPalette;
import academy.moodcover.model.MoodPreset;
import academy.moodcover.model.RenderConfig;
import academy.moodcover.model.WeightedVariation;
import java.nio.file.Path;
import java.util.List;

public class RenderConfigService {

    private static final int DEFAULT_THREADS = 1;
    private static final long DEFAULT_SEED = 5L;
    private static final int DEFAULT_SYMMETRY = 1;
    private static final int DEFAULT_COUNT = 1;
    private static final String DEFAULT_OUTPUT = "result.png";
    private static final MoodPreset DEFAULT_PRESET = MoodPreset.CHILL;

    private final JsonLoader jsonLoader;

    public RenderConfigService(JsonLoader jsonLoader) {
        this.jsonLoader = jsonLoader;
    }

    public RenderConfig buildConfig(RenderCommand cli) {
        cli.validate();

        JsonDto json = cli.getConfigPath() != null ? jsonLoader.load(cli.getConfigPath()) : JsonDto.empty();

        String presetName = firstNonNull(nullIfBlank(cli.preset()), nullIfBlank(json.preset()));
        MoodPreset preset = presetName != null ? MoodPreset.fromString(presetName) : DEFAULT_PRESET;

        int width = firstNonNull(cli.width(), json.width(), preset.defaultWidth());
        int height = firstNonNull(cli.height(), json.height(), preset.defaultHeight());
        int iterations = firstNonNull(cli.iterations(), json.iterations(), preset.defaultIterations());
        long seed = firstNonNull(cli.getSeed(), json.seed(), DEFAULT_SEED);
        int threads = firstNonNull(cli.threads(), json.threads(), DEFAULT_THREADS);
        int symmetry = firstNonNull(cli.symmetry(), json.symmetry(), DEFAULT_SYMMETRY);
        int count = firstNonNull(cli.count(), json.count(), DEFAULT_COUNT);
        Path output = Path.of(firstNonNull(nullIfBlank(cli.output()), nullIfBlank(json.output()), DEFAULT_OUTPUT));

        String paletteName = firstNonNull(nullIfBlank(cli.palette()), nullIfBlank(json.palette()));
        ColorPalette palette = paletteName != null ? ColorPalette.fromString(paletteName) : preset.defaultPalette();

        List<AffineParams> affineParams =
                firstNonNull(cli.parsedAffineParams(), json.parsedAffineParams(), preset.defaultAffineParams());
        List<WeightedVariation> functions =
                firstNonNull(cli.parsedFunctions(), json.parsedFunctions(), preset.defaultFunctions());

        return RenderConfig.builder()
                .width(width)
                .height(height)
                .iterations(iterations)
                .seed(seed)
                .threads(threads)
                .symmetry(symmetry)
                .count(count)
                .output(output)
                .palette(palette)
                .affineParams(affineParams)
                .functions(functions)
                .build();
    }

    @SuppressWarnings("NullAway")
    private static String nullIfBlank(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }

    @SuppressWarnings("NullAway")
    @SafeVarargs
    private static <T> T firstNonNull(T... values) {
        for (T value : values) {
            if (value != null) {
                return value;
            }
        }
        return null;
    }
}
