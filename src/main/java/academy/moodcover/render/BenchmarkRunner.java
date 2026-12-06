package academy.moodcover.render;

import academy.moodcover.model.RenderConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BenchmarkRunner {

    private static final List<Integer> THREAD_COUNTS = List.of(1, 2, 4, 8);
    private static final double NANOS_IN_MILLI = 1_000_000.0;
    private static final double MIN_MILLIS = 0.001;

    public record BenchmarkEntry(int threads, double timeMs, double speedup) {}

    public record BenchmarkReport(List<BenchmarkEntry> entries, String textTable) {}

    public BenchmarkReport run(RenderConfig baseConfig) {
        List<BenchmarkEntry> entries = new ArrayList<>(THREAD_COUNTS.size());
        double baselineMs = 0.0;

        for (int threads : THREAD_COUNTS) {
            RenderConfig runConfig = baseConfig.withThreads(threads);
            long start = System.nanoTime();
            new FlameRender(runConfig).generate();
            long elapsedNanos = System.nanoTime() - start;

            double timeMs = Math.max(MIN_MILLIS, elapsedNanos / NANOS_IN_MILLI);
            if (threads == 1) {
                baselineMs = timeMs;
            }
            double speedup = baselineMs / timeMs;
            entries.add(new BenchmarkEntry(threads, timeMs, speedup));
        }

        return new BenchmarkReport(List.copyOf(entries), formatTextTable(entries));
    }

    private String formatTextTable(List<BenchmarkEntry> entries) {
        StringBuilder sb = new StringBuilder();
        sb.append("| Threads | Time (ms) | Speedup |\n");
        sb.append("|---------|-----------|---------|\n");
        for (BenchmarkEntry entry : entries) {
            sb.append(String.format(
                    Locale.ROOT, "| %7d | %9.2f | %6.2fx |\n", entry.threads(), entry.timeMs(), entry.speedup()));
        }
        return sb.toString();
    }
}
