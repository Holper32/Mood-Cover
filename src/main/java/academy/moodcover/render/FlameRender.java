package academy.moodcover.render;

import academy.moodcover.model.AffineParams;
import academy.moodcover.model.Point;
import academy.moodcover.model.RenderConfig;
import academy.moodcover.model.RgbColor;
import academy.moodcover.model.WeightedVariation;
import academy.moodcover.variation.Variation;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FlameRender {

    private static final int WARMUP_ITERATIONS = 20;
    private static final double INITIAL_COLOR_CHANNEL = 0.5;
    private static final RgbColor INITIAL_COLOR =
            new RgbColor(INITIAL_COLOR_CHANNEL, INITIAL_COLOR_CHANNEL, INITIAL_COLOR_CHANNEL);

    private final RenderConfig renderConfig;
    private final Random random;

    public FlameRender(RenderConfig renderConfig) {
        this.renderConfig = renderConfig;
        this.random = new Random(renderConfig.seed());
    }

    public BufferedImage generate() {

        double startX = random.nextDouble(-1.0, 1.0);
        double startY = random.nextDouble(-1.0, 1.0);
        Point currentPoint = new Point(startX, startY);

        FractalBuffer buffer = new FractalBuffer(renderConfig.width(), renderConfig.height());
        List<RgbColor> randomRgb = randomRgb();

        double totalWeight = 0.0;
        for (WeightedVariation fn : renderConfig.functions()) {
            totalWeight += fn.weight();
        }
        StepState step = new StepState(currentPoint, INITIAL_COLOR);

        for (int i = 0; i < WARMUP_ITERATIONS; i++) {

            step = performStep(step, totalWeight, randomRgb);
        }
        for (int i = 0; i < renderConfig.iterations(); i++) {
            step = performStep(step, totalWeight, randomRgb);
            int px = (int) ((step.point().x() + 1.0) / 2.0 * renderConfig.width());
            int py = (int) ((1.0 - step.point().y()) / 2.0 * renderConfig.height());
            buffer.addHit(px, py, step.color());
        }
        return buffer.toBufferedImage();
    }

    private List<RgbColor> randomRgb() {
        List<RgbColor> functionColors = new ArrayList<>();
        for (int i = 0; i < renderConfig.functions().size(); i++) {
            functionColors.add(new RgbColor(random.nextDouble(), random.nextDouble(), random.nextDouble()));
        }
        return functionColors;
    }

    private int selectWeightedFunctionIndex(double totalWeight) {
        double r = random.nextDouble() * totalWeight;
        List<WeightedVariation> functions = renderConfig.functions();
        for (int i = 0; i < functions.size(); i++) {
            r -= functions.get(i).weight();
            if (r <= 0.0) {
                return i;
            }
        }
        return functions.size() - 1;
    }

    private record StepState(Point point, RgbColor color) {}

    private StepState performStep(StepState current, double totalWeight, List<RgbColor> functionColors) {
        List<AffineParams> affines = renderConfig.affineParams();
        AffineParams affine = affines.get(random.nextInt(affines.size()));

        int fnInd = selectWeightedFunctionIndex(totalWeight);
        Variation variation = renderConfig.functions().get(fnInd).variation();

        Point nextPoint = variation.apply(affine.applyPoint(current.point()));
        RgbColor nextColor = current.color().blendWith(functionColors.get(fnInd));
        return new StepState(nextPoint, nextColor);
    }
}
