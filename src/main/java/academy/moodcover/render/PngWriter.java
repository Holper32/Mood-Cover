package academy.moodcover.render;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

public class PngWriter {

    public void write(Path path, BufferedImage image) {
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            boolean written = ImageIO.write(image, "png", path.toFile());
            if (!written) {
                throw new IllegalStateException("Не найден обработчик для формата PNG");
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось сохранить PNG в файл: " + path, e);
        }
    }
}
