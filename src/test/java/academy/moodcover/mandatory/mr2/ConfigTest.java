package academy.moodcover.mandatory.mr2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.groups.Tuple.tuple;

import academy.moodcover.Service.RenderConfigService;
import academy.moodcover.cli.RenderCommand;
import academy.moodcover.config.JsonLoader;
import academy.moodcover.model.AffineParams;
import academy.moodcover.model.ColorPalette;
import academy.moodcover.model.MoodPreset;
import academy.moodcover.model.RenderConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

/** Обязательные тесты: конфигурация. */
@DisplayName("MR2. Конфигурация")
class ConfigTest {

    private static final Path EXAMPLE_CONFIG = Path.of("config/chill.example.json");

    private final JsonLoader jsonLoader = new JsonLoader();
    private final RenderConfigService configService = new RenderConfigService(jsonLoader);

    private RenderConfig parseAndBuild(String... args) {
        RenderCommand command = new RenderCommand();
        new CommandLine(command).parseArgs(args);
        return configService.buildConfig(command);
    }

    @ParameterizedTest
    @ValueSource(strings = {"--width", "--height", "--iterations", "--threads"})
    @DisplayName("Значение <= 0 для \"{0}\" отклоняется")
    void nonPositiveNumbersAreRejected(String option) {
        assertThatThrownBy(() -> parseAndBuild(option, "0"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("больше 0");

        assertThatThrownBy(() -> parseAndBuild(option, "-5"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("больше 0");
    }

    @Test
    @DisplayName("Пустой список трансформаций отклоняется")
    void emptyFunctionListIsRejected(@TempDir Path tempDir) throws IOException {
        assertThatThrownBy(() -> parseAndBuild("--functions", ""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("функций");

        Path emptyFunctionsJson = tempDir.resolve("empty-functions.json");
        Files.writeString(emptyFunctionsJson, """
                {
                  "functions": []
                }
                """);

        assertThatThrownBy(() -> parseAndBuild("--config", emptyFunctionsJson.toString()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("функций");
    }

    @Test
    @DisplayName("Неизвестная трансформация отклоняется с понятным сообщением")
    void unknownFunctionIsRejected() {
        assertThatThrownBy(() -> parseAndBuild("--functions", "unknown_transform:1.0"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("unknown_transform");
    }

    @Test
    @DisplayName("Файл вывода без расширения .png отклоняется")
    void outputWithoutPngExtensionIsRejected() {
        assertThatThrownBy(() -> parseAndBuild("--output", "cover.jpg"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(".png");
    }

    @Test
    @DisplayName("Параметры читаются из JSON-конфига")
    void parametersAreReadFromJson() {
        RenderConfig config = parseAndBuild("--config", EXAMPLE_CONFIG.toString());

        assertThat(config.width()).isEqualTo(1920);
        assertThat(config.height()).isEqualTo(1080);
        assertThat(config.iterations()).isEqualTo(2500);
        assertThat(config.seed()).isEqualTo(5L);
        assertThat(config.threads()).isEqualTo(1);
        assertThat(config.output()).isEqualTo(Path.of("result.png"));
        assertThat(config.palette()).isEqualTo(ColorPalette.WARM);

        assertThat(config.functions())
                .extracting(fn -> fn.variation().getClass().getSimpleName(), fn -> fn.weight())
                .containsExactly(
                        tuple("Swirl", 1.0),
                        tuple("Horseshoe", 0.8),
                        tuple("Spherical", 0.6),
                        tuple("Sinusoidal", 0.4));

        assertThat(config.affineParams())
                .containsExactly(
                        new AffineParams(0.5, 0.0, 0.0, 0.0, 0.5, 0.0),
                        new AffineParams(-0.4, 0.3, 0.2, 0.3, 0.4, -0.1),
                        new AffineParams(0.3, -0.5, -0.2, 0.5, 0.3, 0.1));
    }

    @Test
    @DisplayName("Невалидный JSON отклоняется")
    void invalidJsonIsRejected(@TempDir Path tempDir) throws IOException {
        Path brokenJson = tempDir.resolve("broken.json");
        Files.writeString(brokenJson, "{ \"width\": 800, broken ");

        assertThatThrownBy(() -> parseAndBuild("--config", brokenJson.toString()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("JSON");
    }

    @Test
    @DisplayName("Пропущенные в конфиге поля заполняются значениями по умолчанию")
    void defaultsFillTheGaps(@TempDir Path tempDir) throws IOException {
        Path partialJson = tempDir.resolve("partial.json");
        Files.writeString(partialJson, """
                {
                  "width": 1024
                }
                """);

        RenderConfig config = parseAndBuild("--config", partialJson.toString());
        MoodPreset defaultPreset = MoodPreset.CHILL;

        assertThat(config.width()).isEqualTo(1024);
        assertThat(config.height()).isEqualTo(defaultPreset.defaultHeight());
        assertThat(config.iterations()).isEqualTo(defaultPreset.defaultIterations());
        assertThat(config.seed()).isEqualTo(5L);
        assertThat(config.threads()).isEqualTo(1);
        assertThat(config.output()).isEqualTo(Path.of("result.png"));
        assertThat(config.palette()).isEqualTo(defaultPreset.defaultPalette());
        assertThat(config.affineParams()).isEqualTo(defaultPreset.defaultAffineParams());
        assertThat(config.functions()).isEqualTo(defaultPreset.defaultFunctions());
    }

    @Test
    @DisplayName("CLI важнее конфига: JSON threads=2 плюс --threads 4 дают 4")
    void cliOverridesJson(@TempDir Path tempDir) throws IOException {
        Path configFile = tempDir.resolve("override.json");
        Files.writeString(configFile, """
                {
                  "threads": 2,
                  "width": 1280
                }
                """);

        RenderConfig config = parseAndBuild("--config", configFile.toString(), "--threads", "4");

        assertThat(config.threads()).isEqualTo(4);
        assertThat(config.width()).isEqualTo(1280);

        RenderConfig exampleOverridden = parseAndBuild(
                "--config", EXAMPLE_CONFIG.toString(),
                "--threads", "4",
                "--palette", "neon");

        assertThat(exampleOverridden.threads()).isEqualTo(4);
        assertThat(exampleOverridden.palette()).isEqualTo(ColorPalette.NEON);
        assertThat(exampleOverridden.width()).isEqualTo(1920);
    }
}
