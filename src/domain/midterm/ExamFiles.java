package domain.midterm;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;

public class ExamFiles {

    private ExamFiles() {

    }

    public static void writeNewText(File file, String text)
            throws IOException {

        if (file == null || file.getPath().isBlank()) {
            throw new IllegalArgumentException("Invalid file");
        }

        if (text == null) {
            throw new IllegalArgumentException("Text cannot be null");
        }

        Files.writeString(
                file.toPath(),
                text,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE
        );
    }

    public static String readText(File file)
            throws IOException {

        if (file == null || file.getPath().isBlank()) {
            throw new IllegalArgumentException("Invalid file");
        }

        return Files.readString(
                file.toPath(),
                StandardCharsets.UTF_8
        );
    }
}
