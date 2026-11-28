package academy.moodcover.model;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public record RenderConfig(
        int width,
        int height,
        int iterations,
        long seed,
        int threads,
        Path output,
        ColorPalette palette,
        List<AffineParams> affineParams,
        List<WeightedVariation> functions) {

    public RenderConfig {
        validate(width, height, iterations, threads, output, palette, affineParams, functions);
        affineParams = List.copyOf(affineParams);
        functions = List.copyOf(functions);
    }

    private static void validate(
            int width,
            int height,
            int iterations,
            int threads,
            Path output,
            ColorPalette palette,
            List<AffineParams> affineParams,
            List<WeightedVariation> functions) {
        if (width <= 0) {
            throw new IllegalArgumentException("Ширина изображения должна быть больше 0, получено: " + width);
        }
        if (height <= 0) {
            throw new IllegalArgumentException("Высота изображения должна быть больше 0, получено: " + height);
        }
        if (iterations <= 0) {
            throw new IllegalArgumentException("Количество итераций должно быть больше 0, получено: " + iterations);
        }
        if (threads <= 0) {
            throw new IllegalArgumentException("Количество потоков должно быть больше 0, получено: " + threads);
        }
        Objects.requireNonNull(output, "Путь к выходному файлу не может быть null");
        if (!output.toString().toLowerCase(Locale.ROOT).endsWith(".png")) {
            throw new IllegalArgumentException("Выходной файл должен иметь расширение .png, получено: " + output);
        }
        Objects.requireNonNull(palette, "Палитра цветов не может быть null");
        Objects.requireNonNull(affineParams, "Список аффинных преобразований не может быть null");
        if (affineParams.isEmpty()) {
            throw new IllegalArgumentException("Список аффинных преобразований не может быть пустым");
        }
        Objects.requireNonNull(functions, "Список функций не может быть null");
        if (functions.isEmpty()) {
            throw new IllegalArgumentException("Список функций не может быть пустым");
        }
    }
}
