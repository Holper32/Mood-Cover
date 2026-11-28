package academy.moodcover.model;

import java.util.List;
import java.util.Locale;

public enum ColorPalette {
    WARM(List.of(
            new RgbColor(1.0, 0.25, 0.05),
            new RgbColor(1.0, 0.55, 0.0),
            new RgbColor(1.0, 0.85, 0.15),
            new RgbColor(0.85, 0.15, 0.2))),
    COLD(List.of(
            new RgbColor(0.05, 0.35, 0.95),
            new RgbColor(0.0, 0.75, 0.95),
            new RgbColor(0.35, 0.15, 0.85),
            new RgbColor(0.6, 0.9, 1.0))),
    NEON(List.of(
            new RgbColor(1.0, 0.0, 0.55),
            new RgbColor(0.0, 1.0, 0.85),
            new RgbColor(0.65, 0.0, 1.0),
            new RgbColor(0.2, 1.0, 0.1))),
    PASTEL(List.of(
            new RgbColor(1.0, 0.72, 0.77),
            new RgbColor(0.71, 0.85, 1.0),
            new RgbColor(0.76, 0.96, 0.82),
            new RgbColor(0.95, 0.82, 1.0))),
    MONO(List.of(
            new RgbColor(1.0, 1.0, 1.0),
            new RgbColor(0.75, 0.75, 0.75),
            new RgbColor(0.5, 0.5, 0.5),
            new RgbColor(0.9, 0.9, 0.9)));

    private final List<RgbColor> colors;

    ColorPalette(List<RgbColor> colors) {
        this.colors = colors;
    }

    public RgbColor colorForIndex(int index) {
        return colors.get(Math.floorMod(index, colors.size()));
    }

    public static ColorPalette fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Ошибка: название палитры не может быть пустым");
        }
        try {
            return ColorPalette.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Ошибка: неизвестная палитра: " + value.trim());
        }
    }
}
