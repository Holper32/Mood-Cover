package academy.moodcover.model;

import java.nio.file.Path;
import java.util.List;

public record RenderConfig(
        int width,
        int height,
        int iterations,
        long seed,
        int threads,
        Path output,
        ColorPalette palette,
        List<AffineParams> affineParams,
        List<WeightedVariation> functions) {}
