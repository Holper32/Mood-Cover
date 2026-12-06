package academy.moodcover.valdate;

import academy.moodcover.model.AffineParams;
import academy.moodcover.model.ColorPalette;
import academy.moodcover.model.MoodPreset;
import academy.moodcover.model.WeightedVariation;
import java.util.List;
import java.util.Locale;

public interface CommonParams {

    Integer width();

    Integer height();

    Integer iterations();

    Integer threads();

    Integer symmetry();

    Integer count();

    String output();

    String preset();

    String palette();

    List<AffineParams> parsedAffineParams();

    List<WeightedVariation> parsedFunctions();

    default void validateCommon() {
        checkPositive(width(), "Ширина изображения (width)");
        checkPositive(height(), "Высота изображения (height)");
        checkPositive(iterations(), "Количество итераций (iterations)");
        checkPositive(threads(), "Количество потоков (threads)");
        checkPositive(symmetry(), "Уровень симметрии (symmetry)");
        checkPositive(count(), "Количество изображений (count)");

        if (output() != null
                && !output().isBlank()
                && !output().toLowerCase(Locale.ROOT).endsWith(".png")) {
            throw new IllegalArgumentException(
                    "Ошибка: выходной файл должен иметь расширение .png, получено: " + output());
        }

        if (preset() != null && !preset().isBlank()) {
            MoodPreset.fromString(preset());
        }

        if (palette() != null && !palette().isBlank()) {
            ColorPalette.fromString(palette());
        }

        List<AffineParams> affines = parsedAffineParams();
        if (affines != null && affines.isEmpty()) {
            throw new IllegalArgumentException("Ошибка: список аффинных преобразований не может быть пустым");
        }

        List<WeightedVariation> funcs = parsedFunctions();
        if (funcs != null && funcs.isEmpty()) {
            throw new IllegalArgumentException("Ошибка: список функций не может быть пустым");
        }
    }

    private static void checkPositive(Integer value, String name) {
        if (value != null && value <= 0) {
            throw new IllegalArgumentException("Ошибка: " + name + " должно быть больше 0, получено: " + value);
        }
    }
}
