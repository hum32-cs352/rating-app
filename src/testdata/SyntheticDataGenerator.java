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

/** Ibrahim Shamsi. Practice data only. Use separate new generators with the same
 * seed when comparing output. This class does NOT use actual students' data.
 */
public final class SyntheticDataGenerator {
    private final Random random;
    private static int createdCount;

    public SyntheticDataGenerator() { this(352L); }
    public SyntheticDataGenerator(long seed) {
        this.random = new Random(seed);
        createdCount++;
    }

    // Number from 1. C001, C002, ...; SectionName.C. For names use "Demo" +
    // random.nextInt(10000). Odd enrolments are the three-digit text 001, 003, ...
    // and even enrolments are null. Use Locale.ROOT with %03d. No commas in names.
    private Student nextStudent(int number) {
        // TODO Ibrahim Shamsi: Construct a new A02 Student with the defined fields.
        throw new UnsupportedOperationException("TODO: Ibrahim Shamsi");
    }

    public Student[] generateStudents(int count) {
        // TODO Ibrahim Shamsi: Reject negative counts. Allocate a fresh array and fill it in order.
        throw new UnsupportedOperationException("TODO: Ibrahim Shamsi");
    }

    // Stream rows directly (no full array). Header: seatNo,name,sectionName,enrolmentNo
    // Write a blank last field for null. Create parent folders as needed, UTF-8.
    public void writeStudents(Path path, int count) throws IOException {
        // TODO Ibrahim Shamsi: Reject null path/negative count; write header plus count rows.
        throw new UnsupportedOperationException("TODO: Ibrahim Shamsi");
    }

    public static int getCreatedCount() { return createdCount; }
    @Override public String toString() { return "C09 synthetic roster generator"; }
}
