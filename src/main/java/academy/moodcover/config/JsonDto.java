package academy.moodcover.config;

import academy.moodcover.model.AffineParams;
import academy.moodcover.model.WeightedVariation;
import academy.moodcover.valdate.CommonParams;
import java.util.List;

public record JsonDto(
        Integer width,
        Integer height,
        Integer iterations,
        Long seed,
        Integer threads,
        Integer symmetry,
        Integer count,
        String output,
        String preset,
        String palette,
        List<AffineDto> affineParams,
        List<FunctionDto> functions)
        implements CommonParams {

    @SuppressWarnings("NullAway")
    public static JsonDto empty() {
        return new JsonDto(null, null, null, null, null, null, null, null, null, null, null, null);
    }

    public void validate() {
        validateCommon();
    }

    public record FunctionDto(String name, Double weight) {}

    public record AffineDto(Double a, Double b, Double c, Double d, Double e, Double f) {}

    @Override
    public List<AffineParams> parsedAffineParams() {
        return ParamConverter.fromAffineDtos(affineParams);
    }

    @Override
    public List<WeightedVariation> parsedFunctions() {
        return ParamConverter.fromFunctionDtos(functions);
    }
}
