package academy.moodcover.model;

import academy.moodcover.variation.Variation;
import java.util.Objects;

public record WeightedVariation(Variation variation, double weight) {
    public WeightedVariation {
        Objects.requireNonNull(variation, "Вариация не может быть null");
        if (Double.isNaN(weight) || Double.isInfinite(weight) || weight <= 0.0) {
            throw new IllegalArgumentException("Вес вариации должен быть положительным числом, получено: " + weight);
        }
    }
}
