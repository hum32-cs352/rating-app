package testdata;

import domain.Student;
import domain.SectionName;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Random;

public final class SyntheticDataGenerator {
    private final Random random;
    private static int createdCount;

    public SyntheticDataGenerator() {
        this(352L);
    }

    public SyntheticDataGenerator(long seed) {
        this.random = new Random(seed);
        createdCount++;
    }

    private Student nextStudent(int number) {
        String seatNo = String.format(Locale.ROOT, "C%03d", number);
        String name = "Demo" + random.nextInt(10000);
        String enrolmentNo = (number % 2 == 1)
                ? String.format(Locale.ROOT, "%03d", number)
                : null;
        return new Student(seatNo, name, SectionName.C, enrolmentNo);
    }

    public Student[] generateStudents(int count) {
        if (count < 0) {
            throw new IllegalArgumentException("count must not be negative");
        }
        Student[] students = new Student[count];
        for (int i = 0; i < count; i++) {
            students[i] = nextStudent(i + 1);
        }
        return students;
    }

    public void writeStudents(Path path, int count) throws IOException {
        if (path == null) {
            throw new IllegalArgumentException("path must not be null");
        }
        if (count < 0) {
            throw new IllegalArgumentException("count must not be negative");
        }
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write("seatNo,name,sectionName,enrolmentNo\r\n");
            for (int i = 1; i <= count; i++) {
                Student s = nextStudent(i);
                writer.write(s.getSeatNo());
                writer.write(',');
                writer.write(s.getName());
                writer.write(',');
                writer.write(s.getSectionName().name());
                writer.write(',');
                if (s.getEnrolmentNo() != null) {
                    writer.write(s.getEnrolmentNo());
                }
                writer.write("\r\n");
            }
        }
    }

    public static int getCreatedCount() {
        return createdCount;
    }

    @Override
    public String toString() {
        return "C09 synthetic roster generator";
    }
}
