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
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

public class FlameRender {

    private static final Logger LOGGER = System.getLogger(FlameRender.class.getName());
    private static final int WARMUP_ITERATIONS = 20;
    private static final int PROGRESS_STEPS = 5;
    private static final double INITIAL_COLOR_CHANNEL = 0.5;
    private static final long PERCENT_MULTIPLIER = 100L;
    private static final double FULL_CIRCLE_RAD = 2.0 * Math.PI;
    private static final double HALF = 2.0;
    private static final RgbColor INITIAL_COLOR =
            new RgbColor(INITIAL_COLOR_CHANNEL, INITIAL_COLOR_CHANNEL, INITIAL_COLOR_CHANNEL);

    private final RenderConfig renderConfig;

    public FlameRender(RenderConfig renderConfig) {
        this.renderConfig = renderConfig;
    }

    public BufferedImage generate() {
        int totalIterations = renderConfig.iterations();
        int threadCount = renderConfig.threads();
        LOGGER.log(
                Level.INFO,
                "Старт рендера: {0}x{1}, итераций: {2}, потоков: {3}, seed: {4}, палитра: {5}, symmetry: {6}",
                renderConfig.width(),
                renderConfig.height(),
                totalIterations,
                threadCount,
                renderConfig.seed(),
                renderConfig.palette(),
                renderConfig.symmetry());

        List<RgbColor> transformColors = paletteColors();
        AtomicInteger completedCounter = new AtomicInteger(0);
        int logInterval = Math.max(1, totalIterations / PROGRESS_STEPS);

        FractalBuffer mergedBuffer = new FractalBuffer(renderConfig.width(), renderConfig.height());

        if (threadCount == 1) {
            FractalBuffer single =
                    renderWorker(0, totalIterations, totalIterations, transformColors, completedCounter, logInterval);
            mergedBuffer.merge(single);
        } else {
            runParallel(threadCount, totalIterations, transformColors, completedCounter, logInterval, mergedBuffer);
        }

        LOGGER.log(Level.INFO, "Рендер завершён (100%), сохранение в {0}", renderConfig.output());
        return mergedBuffer.toBufferedImage();
    }

    private void runParallel(
            int threadCount,
            int totalIterations,
            List<RgbColor> transformColors,
            AtomicInteger completedCounter,
            int logInterval,
            FractalBuffer mergedBuffer) {
        int baseChunk = totalIterations / threadCount;
        int remainder = totalIterations % threadCount;

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            List<Callable<FractalBuffer>> tasks = new ArrayList<>(threadCount);
            for (int t = 0; t < threadCount; t++) {
                int workerIndex = t;
                int workerIterations = baseChunk + (t < remainder ? 1 : 0);
                tasks.add(() -> renderWorker(
                        workerIndex,
                        workerIterations,
                        totalIterations,
                        transformColors,
                        completedCounter,
                        logInterval));
            }
            List<Future<FractalBuffer>> futures = executor.invokeAll(tasks);
            for (Future<FractalBuffer> future : futures) {
                mergedBuffer.merge(future.get());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Ошибка: рендер был прерван", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Ошибка при многопоточном рендере: " + e.getCause(), e);
        } finally {
            executor.shutdownNow();
        }
    }

    private FractalBuffer renderWorker(
            int workerIndex,
            int iterations,
            int totalIterations,
            List<RgbColor> transformColors,
            AtomicInteger completedCounter,
            int logInterval) {
        FractalBuffer localBuffer = new FractalBuffer(renderConfig.width(), renderConfig.height());
        if (iterations <= 0) {
            return localBuffer;
        }

        Random random = new Random(renderConfig.seed() + workerIndex);
        Point currentPoint = new Point(random.nextDouble(-1.0, 1.0), random.nextDouble(-1.0, 1.0));
        StepState step = new StepState(currentPoint, INITIAL_COLOR);

        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            step = performStep(step, random, transformColors);
        }

        int symmetry = renderConfig.symmetry();
        double angleStep = FULL_CIRCLE_RAD / symmetry;

        for (int i = 0; i < iterations; i++) {
            step = performStep(step, random, transformColors);
            plotWithSymmetry(localBuffer, step, symmetry, angleStep);

            int completed = completedCounter.incrementAndGet();
            if (completed % logInterval == 0 && completed < totalIterations) {
                int percent = (int) ((completed * PERCENT_MULTIPLIER) / totalIterations);
                LOGGER.log(Level.INFO, "Прогресс рендера: {0}% ({1}/{2})", percent, completed, totalIterations);
            }
        }
        return localBuffer;
    }

    private void plotWithSymmetry(FractalBuffer buffer, StepState step, int symmetry, double angleStep) {
        double x = step.point().x();
        double y = step.point().y();
        int width = renderConfig.width();
        int height = renderConfig.height();

        for (int s = 0; s < symmetry; s++) {
            double theta = s * angleStep;
            double cos = Math.cos(theta);
            double sin = Math.sin(theta);
            double rotX = x * cos - y * sin;
            double rotY = x * sin + y * cos;

            int px = (int) ((rotX + 1.0) / HALF * width);
            int py = (int) ((1.0 - rotY) / HALF * height);
            buffer.addHit(px, py, step.color());
        }
    }

    private List<RgbColor> paletteColors() {
        List<RgbColor> transformColors = new ArrayList<>();
        for (int i = 0; i < renderConfig.affineParams().size(); i++) {
            transformColors.add(renderConfig.palette().colorForIndex(i));
        }
        return transformColors;
    }

    private record StepState(Point point, RgbColor color) {}

    private StepState performStep(StepState current, Random random, List<RgbColor> transformColors) {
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
