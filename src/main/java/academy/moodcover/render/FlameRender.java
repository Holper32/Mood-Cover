package academy.moodcover.render;

import academy.moodcover.model.AffineParams;
import academy.moodcover.model.Point;
import academy.moodcover.model.RenderConfig;
import academy.moodcover.model.RgbColor;
import academy.moodcover.model.WeightedVariation;
import java.awt.image.BufferedImage;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FlameRender {

    private static final Logger LOGGER = System.getLogger(FlameRender.class.getName());
    private static final int WARMUP_ITERATIONS = 20;
    private static final int PROGRESS_STEPS = 20;
    private static final double INITIAL_COLOR_CHANNEL = 0.5;
    private static final long PERCENT_MULTIPLIER = 100L;
    private static final RgbColor INITIAL_COLOR =
            new RgbColor(INITIAL_COLOR_CHANNEL, INITIAL_COLOR_CHANNEL, INITIAL_COLOR_CHANNEL);

    private final RenderConfig renderConfig;
    private final Random random;

    public FlameRender(RenderConfig renderConfig) {
        this.renderConfig = renderConfig;
        this.random = new Random(renderConfig.seed());
    }

    public BufferedImage generate() {
        int totalIterations = renderConfig.iterations();
        LOGGER.log(
                Level.INFO,
                "Старт рендера: {0}x{1}, итераций: {2}, seed: {3}, палитра: {4}",
                renderConfig.width(),
                renderConfig.height(),
                totalIterations,
                renderConfig.seed(),
                renderConfig.palette());

        double startX = random.nextDouble(-1.0, 1.0);
        double startY = random.nextDouble(-1.0, 1.0);
        Point currentPoint = new Point(startX, startY);

        FractalBuffer buffer = new FractalBuffer(renderConfig.width(), renderConfig.height());
        List<RgbColor> transformColors = paletteColors();

        StepState step = new StepState(currentPoint, INITIAL_COLOR);

        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            step = performStep(step, transformColors);
        }

        int logInterval = Math.max(1, totalIterations / PROGRESS_STEPS);
        for (int i = 0; i < totalIterations; i++) {
            step = performStep(step, transformColors);
            int px = (int) ((step.point().x() + 1.0) / 2.0 * renderConfig.width());
            int py = (int) ((1.0 - step.point().y()) / 2.0 * renderConfig.height());
            buffer.addHit(px, py, step.color());

            int completed = i + 1;
            if (completed % logInterval == 0 && completed < totalIterations) {
                int percent = (int) ((completed * PERCENT_MULTIPLIER) / totalIterations);
                LOGGER.log(Level.INFO, "Прогресс рендера: {0}% ({1}/{2})", percent, completed, totalIterations);
            }
        }

        LOGGER.log(Level.INFO, "Рендер завершён (100%), сохранение в {0}", renderConfig.output());
        return buffer.toBufferedImage();
    }

    private List<RgbColor> paletteColors() {
        List<RgbColor> transformColors = new ArrayList<>();
        for (int i = 0; i < renderConfig.affineParams().size(); i++) {
            transformColors.add(renderConfig.palette().colorForIndex(i));
        }
        return transformColors;
    }

    private record StepState(Point point, RgbColor color) {}

    private StepState performStep(StepState current, List<RgbColor> transformColors) {
        List<AffineParams> affines = renderConfig.affineParams();
        int affineIdx = random.nextInt(affines.size());
        AffineParams affine = affines.get(affineIdx);

        Point transformed = affine.applyPoint(current.point());

        double sumX = 0.0;
        double sumY = 0.0;
        for (WeightedVariation weighted : renderConfig.functions()) {
            Point applied = weighted.variation().apply(transformed);
            sumX += weighted.weight() * applied.x();
            sumY += weighted.weight() * applied.y();
        }

        if (!Double.isFinite(sumX) || !Double.isFinite(sumY)) {
            return current;
        }

        Point nextPoint = new Point(sumX, sumY);
        RgbColor nextColor = current.color().blendWith(transformColors.get(affineIdx));
        return new StepState(nextPoint, nextColor);
    }
}
