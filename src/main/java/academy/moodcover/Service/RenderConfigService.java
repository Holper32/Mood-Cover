package academy.moodcover.Service;

import academy.moodcover.cli.RenderCommand;
import academy.moodcover.config.JsonDto;
import academy.moodcover.config.JsonLoader;
import academy.moodcover.model.AffineParams;
import academy.moodcover.model.ColorPalette;
import academy.moodcover.model.MoodPreset;
import academy.moodcover.model.RenderConfig;
import academy.moodcover.model.WeightedVariation;
import academy.moodcover.variation.Handkerchief;
import academy.moodcover.variation.Horseshoe;
import academy.moodcover.variation.Linear;
import academy.moodcover.variation.Sinusoidal;
import academy.moodcover.variation.Spherical;
import academy.moodcover.variation.Swirl;
import academy.moodcover.variation.Variation;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RenderConfigService {

    private static final int DEFAULT_THREADS = 1;
    private static final long DEFAULT_SEED = 5L;
    private static final Path DEFAULT_OUTPUT = Path.of("result.png");
    private static final MoodPreset DEFAULT_PRESET = MoodPreset.CHILL;

    private final JsonLoader jsonLoader;

    public RenderConfigService(JsonLoader jsonLoader) {
        this.jsonLoader = jsonLoader;
    }

    public RenderConfig buildConfig(RenderCommand cli) {
        JsonDto json = cli.getConfigPath() != null ? jsonLoader.load(cli.getConfigPath()) : JsonDto.empty();

        String presetName = firstNonNull(cli.getPreset(), json.preset());
        MoodPreset preset = presetName != null ? MoodPreset.fromString(presetName) : DEFAULT_PRESET;

        int width = firstNonNull(cli.getWidth(), json.width(), preset.defaultWidth());
        int height = firstNonNull(cli.getHeight(), json.height(), preset.defaultHeight());
        int iterations = firstNonNull(cli.getIterations(), json.iterations(), preset.defaultIterations());
        long seed = firstNonNull(cli.getSeed(), json.seed(), DEFAULT_SEED);
        int threads = firstNonNull(cli.getThreads(), json.threads(), DEFAULT_THREADS);

        Path output = resolveOutput(cli.getOutput(), json.output());
        ColorPalette palette = resolvePalette(cli.getPalette(), json.palette(), preset);
        List<AffineParams> affineParams = resolveAffineParams(cli.getAffineParams(), json.affineParams(), preset);
        List<WeightedVariation> functions = resolveFunctions(cli.getFunctions(), json.functions(), preset);

        return new RenderConfig(width, height, iterations, seed, threads, output, palette, affineParams, functions);
    }

    private Path resolveOutput(Path cliOutput, String jsonOutput) {
        if (cliOutput != null) {
            return cliOutput;
        }
        if (jsonOutput != null) {
            return Path.of(jsonOutput);
        }
        return DEFAULT_OUTPUT;
    }

    private ColorPalette resolvePalette(String cliPalette, String jsonPalette, MoodPreset preset) {
        String raw = firstNonNull(cliPalette, jsonPalette);
        return raw != null ? ColorPalette.fromString(raw) : preset.defaultPalette();
    }

    private List<AffineParams> resolveAffineParams(
            String cliAffine, List<JsonDto.AffineDto> jsonAffine, MoodPreset preset) {
        if (cliAffine != null) {
            return parseCliAffineParams(cliAffine);
        }
        if (jsonAffine != null) {
            return jsonAffine.stream()
                    .map(dto -> new AffineParams(dto.a(), dto.b(), dto.c(), dto.d(), dto.e(), dto.f()))
                    .toList();
        }
        return preset.defaultAffineParams();
    }

    private List<WeightedVariation> resolveFunctions(
            String cliFunctions, List<JsonDto.FunctionDto> jsonFunctions, MoodPreset preset) {
        if (cliFunctions != null) {
            return parseCliFunctions(cliFunctions);
        }
        if (jsonFunctions != null) {
            return jsonFunctions.stream()
                    .map(dto -> new WeightedVariation(createVariation(dto.name()), dto.weight()))
                    .toList();
        }
        return preset.defaultFunctions();
    }

    private List<AffineParams> parseCliAffineParams(String raw) {
        List<AffineParams> result = new ArrayList<>();
        for (String group : raw.split(";")) {
            String[] parts = group.trim().split(",");
            result.add(new AffineParams(
                    Double.parseDouble(parts[0].trim()),
                    Double.parseDouble(parts[1].trim()),
                    Double.parseDouble(parts[2].trim()),
                    Double.parseDouble(parts[3].trim()),
                    Double.parseDouble(parts[4].trim()),
                    Double.parseDouble(parts[5].trim())));
        }
        return result;
    }

    private List<WeightedVariation> parseCliFunctions(String raw) {
        List<WeightedVariation> result = new ArrayList<>();
        for (String item : raw.split(",")) {
            String[] parts = item.trim().split(":");
            Variation variation = createVariation(parts[0].trim());
            double weight = Double.parseDouble(parts[1].trim());
            result.add(new WeightedVariation(variation, weight));
        }
        return result;
    }

    private Variation createVariation(String name) {
        return switch (name.trim().toLowerCase(Locale.ROOT)) {
            case "linear" -> new Linear();
            case "sinusoidal" -> new Sinusoidal();
            case "spherical" -> new Spherical();
            case "swirl" -> new Swirl();
            case "horseshoe" -> new Horseshoe();
            case "handkerchief" -> new Handkerchief();
            default -> throw new IllegalArgumentException("Error: unknown transformation: " + name);
        };
    }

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
