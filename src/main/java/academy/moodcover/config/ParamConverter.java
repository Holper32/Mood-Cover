package academy.moodcover.config;

import academy.moodcover.model.AffineParams;
import academy.moodcover.model.WeightedVariation;
import academy.moodcover.variation.Handkerchief;
import academy.moodcover.variation.Horseshoe;
import academy.moodcover.variation.Linear;
import academy.moodcover.variation.Sinusoidal;
import academy.moodcover.variation.Spherical;
import academy.moodcover.variation.Swirl;
import academy.moodcover.variation.Variation;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ParamConverter {

    private static final int AFFINE_COEFF_COUNT = 6;

    private ParamConverter() {}

    @SuppressWarnings("NullAway")
    public static List<AffineParams> parseAffine(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        List<AffineParams> result = new ArrayList<>();
        for (String group : raw.split(";", -1)) {
            String[] parts = group.trim().split(",", -1);
            if (parts.length != AFFINE_COEFF_COUNT) {
                throw new IllegalArgumentException(
                        "Ошибка: аффинное преобразование должно содержать 6 чисел (a,b,c,d,e,f), получено: "
                                + parts.length);
            }
            double[] c = new double[AFFINE_COEFF_COUNT];
            for (int i = 0; i < AFFINE_COEFF_COUNT; i++) {
                c[i] = parseFiniteDouble(parts[i].trim(), "коэффициент аффинного преобразования");
            }
            result.add(new AffineParams(c[0], c[1], c[2], c[3], c[4], c[5]));
        }
        return result;
    }

    @SuppressWarnings("NullAway")
    public static List<AffineParams> fromAffineDtos(List<JsonDto.AffineDto> dtos) {
        if (dtos == null) {
            return null;
        }
        return dtos.stream()
                .map(dto -> {
                    if (dto == null
                            || dto.a() == null
                            || dto.b() == null
                            || dto.c() == null
                            || dto.d() == null
                            || dto.e() == null
                            || dto.f() == null) {
                        throw new IllegalArgumentException(
                                "Ошибка: должны быть заданы все 6 коэффициентов аффинного преобразования (a, b, c, d, e, f)");
                    }
                    if (!Double.isFinite(dto.a())
                            || !Double.isFinite(dto.b())
                            || !Double.isFinite(dto.c())
                            || !Double.isFinite(dto.d())
                            || !Double.isFinite(dto.e())
                            || !Double.isFinite(dto.f())) {
                        throw new IllegalArgumentException(
                                "Ошибка: коэффициенты аффинного преобразования должны быть конечными числами");
                    }
                    return new AffineParams(dto.a(), dto.b(), dto.c(), dto.d(), dto.e(), dto.f());
                })
                .toList();
    }

    @SuppressWarnings("NullAway")
    public static List<WeightedVariation> parseFunctions(String raw) {
        if (raw == null) {
            return null;
        }
        if (raw.isBlank()) {
            return List.of();
        }
        List<WeightedVariation> result = new ArrayList<>();
        for (String item : raw.split(",", -1)) {
            String[] parts = item.trim().split(":", -1);
            if (parts.length != 2 || parts[0].isBlank() || parts[1].isBlank()) {
                throw new IllegalArgumentException(
                        "Ошибка: неверный формат функции '" + item + "', ожидается 'имя:вес'");
            }
            Variation variation = createVariation(parts[0].trim());
            double weight = parseFiniteDouble(parts[1].trim(), "вес функции");
            result.add(new WeightedVariation(variation, weight));
        }
        return result;
    }

    @SuppressWarnings("NullAway")
    public static List<WeightedVariation> fromFunctionDtos(List<JsonDto.FunctionDto> dtos) {
        if (dtos == null) {
            return null;
        }
        return dtos.stream()
                .map(dto -> {
                    if (dto == null || dto.name() == null || dto.name().isBlank()) {
                        throw new IllegalArgumentException("Ошибка: название функции не может быть пустым");
                    }
                    if (dto.weight() == null) {
                        throw new IllegalArgumentException("Ошибка: не указан вес для функции '" + dto.name() + "'");
                    }
                    return new WeightedVariation(createVariation(dto.name()), dto.weight());
                })
                .toList();
    }

    private static double parseFiniteDouble(String token, String fieldName) {
        try {
            double value = Double.parseDouble(token);
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException(
                        "Ошибка: " + fieldName + " должен быть конечным числом, получено: " + token);
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ошибка: " + fieldName + " должен быть числом, получено: " + token, e);
        }
    }

    private static Variation createVariation(String name) {
        return switch (name.trim().toLowerCase(Locale.ROOT)) {
            case "linear" -> new Linear();
            case "sinusoidal" -> new Sinusoidal();
            case "spherical" -> new Spherical();
            case "swirl" -> new Swirl();
            case "horseshoe" -> new Horseshoe();
            case "handkerchief" -> new Handkerchief();
            default -> throw new IllegalArgumentException("Ошибка: неизвестная трансформация: " + name.trim());
        };
    }
}
