package academy.moodcover.model;

import academy.moodcover.variation.Handkerchief;
import academy.moodcover.variation.Horseshoe;
import academy.moodcover.variation.Linear;
import academy.moodcover.variation.Sinusoidal;
import academy.moodcover.variation.Spherical;
import academy.moodcover.variation.Swirl;
import java.util.List;
import java.util.Locale;

public enum MoodPreset {
    CHILL(1920, 1080, 2500, ColorPalette.WARM),
    ENERGY(1920, 1080, 15_000, ColorPalette.NEON),
    FOCUS(1600, 900, 10_000, ColorPalette.COLD),
    PARTY(1920, 1080, 20_000, ColorPalette.PASTEL);

    private static final List<WeightedVariation> CHILL_FUNCTIONS = List.of(
            new WeightedVariation(new Swirl(), 1.0),
            new WeightedVariation(new Horseshoe(), 0.8),
            new WeightedVariation(new Spherical(), 0.6),
            new WeightedVariation(new Sinusoidal(), 0.4));

    private static final List<WeightedVariation> ENERGY_FUNCTIONS = List.of(
            new WeightedVariation(new Swirl(), 1.0),
            new WeightedVariation(new Horseshoe(), 0.9),
            new WeightedVariation(new Handkerchief(), 0.6));

    private static final List<WeightedVariation> FOCUS_FUNCTIONS = List.of(
            new WeightedVariation(new Sinusoidal(), 0.8),
            new WeightedVariation(new Linear(), 0.6),
            new WeightedVariation(new Spherical(), 0.25));

    private static final List<WeightedVariation> PARTY_FUNCTIONS = List.of(
            new WeightedVariation(new Handkerchief(), 1.0),
            new WeightedVariation(new Swirl(), 0.8),
            new WeightedVariation(new Horseshoe(), 0.7),
            new WeightedVariation(new Sinusoidal(), 0.5));

    private static final List<AffineParams> CHILL_AFFINES = List.of(
            new AffineParams(0.5, 0.0, 0.0, 0.0, 0.5, 0.0),
            new AffineParams(-0.4, 0.3, 0.2, 0.3, 0.4, -0.1),
            new AffineParams(0.3, -0.5, -0.2, 0.5, 0.3, 0.1));

    private static final List<AffineParams> ENERGY_AFFINES = List.of(
            new AffineParams(0.75, -0.35, 0.0, 0.35, 0.75, 0.0),
            new AffineParams(0.5, 0.25, 0.3, -0.25, 0.5, -0.2),
            new AffineParams(0.5, -0.25, -0.3, 0.25, 0.5, 0.2));

    private static final List<AffineParams> FOCUS_AFFINES = List.of(
            new AffineParams(0.6, 0.0, 0.25, 0.0, 0.6, 0.0),
            new AffineParams(0.6, 0.0, -0.25, 0.0, 0.6, 0.0),
            new AffineParams(0.0, -0.6, 0.0, 0.6, 0.0, 0.25));

    private static final List<AffineParams> PARTY_AFFINES = List.of(
            new AffineParams(0.65, -0.3, 0.15, 0.3, 0.65, -0.15),
            new AffineParams(-0.5, 0.3, -0.2, 0.3, 0.5, 0.2),
            new AffineParams(0.55, 0.2, 0.0, -0.2, 0.55, 0.25));

    private final int defaultWidth;
    private final int defaultHeight;
    private final int defaultIterations;
    private final ColorPalette defaultPalette;

    MoodPreset(int defaultWidth, int defaultHeight, int defaultIterations, ColorPalette defaultPalette) {
        this.defaultWidth = defaultWidth;
        this.defaultHeight = defaultHeight;
        this.defaultIterations = defaultIterations;
        this.defaultPalette = defaultPalette;
    }

    public int defaultWidth() {
        return defaultWidth;
    }

    public int defaultHeight() {
        return defaultHeight;
    }

    public int defaultIterations() {
        return defaultIterations;
    }

    public ColorPalette defaultPalette() {
        return defaultPalette;
    }

    public List<WeightedVariation> defaultFunctions() {
        return switch (this) {
            case CHILL -> CHILL_FUNCTIONS;
            case ENERGY -> ENERGY_FUNCTIONS;
            case FOCUS -> FOCUS_FUNCTIONS;
            case PARTY -> PARTY_FUNCTIONS;
        };
    }

    public List<AffineParams> defaultAffineParams() {
        return switch (this) {
            case CHILL -> CHILL_AFFINES;
            case ENERGY -> ENERGY_AFFINES;
            case FOCUS -> FOCUS_AFFINES;
            case PARTY -> PARTY_AFFINES;
        };
    }

    public static MoodPreset fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Ошибка: название пресета не может быть пустым");
        }
        try {
            return MoodPreset.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Ошибка: неизвестный пресет: " + value.trim());
        }
    }
}
