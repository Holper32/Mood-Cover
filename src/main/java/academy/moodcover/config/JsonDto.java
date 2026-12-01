package academy.moodcover.config;

import java.util.List;

public record JsonDto(
        Integer width,
        Integer height,
        Integer iterations,
        Long seed,
        Integer threads,
        String output,
        String preset,
        String palette,
        List<AffineDto> affineParams,
        List<FunctionDto> functions) {

    public static JsonDto empty() {
        return new JsonDto(null, null, null, null, null, null, null, null, null, null);
    }

    public void validate() {}

    public record FunctionDto(String name, Double weight) {
        public void validate() {}
    }

    public record AffineDto(Double a, Double b, Double c, Double d, Double e, Double f) {
        public void validate() {}
    }
}
