package academy.moodcover.model;

public record RgbColor(
    double r,
    double g,
    double b
) {
    public RgbColor blendWith(RgbColor other) {
        return new RgbColor(
            (this.r + other.r) / 2.0,
            (this.g + other.g) / 2.0,
            (this.b + other.b) / 2.0
        );
    }
}
