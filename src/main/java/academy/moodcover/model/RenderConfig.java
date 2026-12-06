package academy.moodcover.model;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

public final class RenderConfig {

    private final int width;
    private final int height;
    private final int iterations;
    private final long seed;
    private final int threads;
    private final int symmetry;
    private final int count;
    private final Path output;
    private final ColorPalette palette;
    private final List<AffineParams> affineParams;
    private final List<WeightedVariation> functions;

    private RenderConfig(Builder builder) {
        this.width = builder.width;
        this.height = builder.height;
        this.iterations = builder.iterations;
        this.seed = builder.seed;
        this.threads = builder.threads;
        this.symmetry = builder.symmetry;
        this.count = builder.count;
        this.output = Objects.requireNonNull(builder.output, "output");
        this.palette = Objects.requireNonNull(builder.palette, "palette");
        this.affineParams = List.copyOf(Objects.requireNonNull(builder.affineParams, "affineParams"));
        this.functions = List.copyOf(Objects.requireNonNull(builder.functions, "functions"));
    }

    public static Builder builder() {
        return new Builder();
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public int iterations() {
        return iterations;
    }

    public long seed() {
        return seed;
    }

    public int threads() {
        return threads;
    }

    public int symmetry() {
        return symmetry;
    }

    public int count() {
        return count;
    }

    public Path output() {
        return output;
    }

    public ColorPalette palette() {
        return palette;
    }

    public List<AffineParams> affineParams() {
        return affineParams;
    }

    public List<WeightedVariation> functions() {
        return functions;
    }

    public RenderConfig withThreads(int newThreads) {
        return toBuilder().threads(newThreads).build();
    }

    public RenderConfig withSeedAndOutput(long newSeed, Path newOutput) {
        return toBuilder().seed(newSeed).output(newOutput).build();
    }

    private Builder toBuilder() {
        return builder()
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
                .functions(functions);
    }

    public static final class Builder {
        private int width;
        private int height;
        private int iterations;
        private long seed;
        private int threads = 1;
        private int symmetry = 1;
        private int count = 1;
        private @Nullable Path output;
        private @Nullable ColorPalette palette;
        private @Nullable List<AffineParams> affineParams;
        private @Nullable List<WeightedVariation> functions;

        public Builder width(int width) {
            this.width = width;
            return this;
        }

        public Builder height(int height) {
            this.height = height;
            return this;
        }

        public Builder iterations(int iterations) {
            this.iterations = iterations;
            return this;
        }

        public Builder seed(long seed) {
            this.seed = seed;
            return this;
        }

        public Builder threads(int threads) {
            this.threads = threads;
            return this;
        }

        public Builder symmetry(int symmetry) {
            this.symmetry = symmetry;
            return this;
        }

        public Builder count(int count) {
            this.count = count;
            return this;
        }

        public Builder output(Path output) {
            this.output = output;
            return this;
        }

        public Builder palette(ColorPalette palette) {
            this.palette = palette;
            return this;
        }

        public Builder affineParams(List<AffineParams> affineParams) {
            this.affineParams = affineParams;
            return this;
        }

        public Builder functions(List<WeightedVariation> functions) {
            this.functions = functions;
            return this;
        }

        public RenderConfig build() {
            return new RenderConfig(this);
        }
    }
}
