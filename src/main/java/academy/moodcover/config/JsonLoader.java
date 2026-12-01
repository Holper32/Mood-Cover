package academy.moodcover.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;

public class JsonLoader {

    private final ObjectMapper objectMapper;

    public JsonLoader() {
        this.objectMapper = new ObjectMapper();
    }

    public JsonDto load(Path path) {
        validate(path);
        try {
            JsonDto dto = objectMapper.readValue(path.toFile(), JsonDto.class);
            dto.validate();
            return dto;
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось прочитать JSON-конфиг: " + path, e);
        }
    }

    public void validate(Path path) {}
}
