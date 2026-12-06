package academy.moodcover.render;

import academy.moodcover.model.RenderConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public class BenchmarkHtmlFormatter {

    private static final String TEMPLATE = """
            <!DOCTYPE html>
            <html lang="ru">
            <head>
              <meta charset="UTF-8">
              <title>MoodCover Benchmark</title>
              <style>
                body { font-family: sans-serif; margin: 24px; }
                table { border-collapse: collapse; margin-top: 12px; }
                th, td { border: 1px solid #ccc; padding: 8px 14px; text-align: left; }
                th { background: #f4f4f4; }
              </style>
            </head>
            <body>
              <h2>MoodCover Benchmark</h2>
              <p>Конфиг: %dx%d, итераций: %d, палитра: %s, symmetry: %d, seed: %d</p>
              <p>Путь к PNG: %s</p>
              <table>
                <tr><th>Threads</th><th>Time ms</th><th>Speedup</th></tr>
                %s
              </table>
            </body>
            </html>
            """;

    public String format(RenderConfig config, BenchmarkRunner.BenchmarkReport report) {
        String rows = buildTableRows(report.entries());
        return TEMPLATE.formatted(
                config.width(),
                config.height(),
                config.iterations(),
                config.palette(),
                config.symmetry(),
                config.seed(),
                config.output(),
                rows);
    }

    public void save(Path path, RenderConfig config, BenchmarkRunner.BenchmarkReport report) {
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(path, format(config, report));
        } catch (IOException e) {
            throw new IllegalStateException("Ошибка записи HTML-отчёта в " + path, e);
        }
    }

    private String buildTableRows(List<BenchmarkRunner.BenchmarkEntry> entries) {
        StringBuilder rows = new StringBuilder();
        for (BenchmarkRunner.BenchmarkEntry entry : entries) {
            rows.append(String.format(
                    Locale.ROOT,
                    "<tr><td>%d</td><td>%.2f</td><td>%.2fx</td></tr>%n",
                    entry.threads(),
                    entry.timeMs(),
                    entry.speedup()));
        }
        return rows.toString();
    }
}
