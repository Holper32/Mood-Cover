package academy.moodcover.config;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class JsonLoader {

    private final ObjectMapper objectMapper;

    public JsonLoader() {
        this.objectMapper = new ObjectMapper().enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    }

    public JsonDto load(Path path) {
        validate(path);
        try {
            JsonDto dto = objectMapper.readValue(path.toFile(), JsonDto.class);
            if (dto == null) {
                throw new IllegalArgumentException("Ошибка: файл конфигурации пуст: " + path);
            }
            dto.validate();
            return dto;
        } catch (JacksonException e) {
            throw new IllegalArgumentException(
                    "Ошибка: некорректный JSON в файле '" + path + "': " + e.getOriginalMessage(), e);
        } catch (IOException e) {
            throw new IllegalArgumentException(
                    "Ошибка: не удалось прочитать файл конфигурации '" + path + "': " + e.getMessage(), e);
        }
    }

    public void validate(Path path) {
        if (path == null || !Files.exists(path) || !Files.isRegularFile(path)) {
            throw new IllegalArgumentException("Ошибка: файл конфигурации не найден: " + path);
        }
    }
}
