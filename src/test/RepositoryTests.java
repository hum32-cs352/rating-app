package test;

import domain.*;
import pilot.b09.student.*;
import testdata.SyntheticDataGenerator;
import java.nio.file.*;
import java.util.*;

public final class RepositoryTests {
    private RepositoryTests() { }

    // Supplied fixture. Use this for R1, R2 and the S cases, even before R3/R4 are ready.
    static List<Student> sample() {
        return List.of(new Student("C001", "Noor Demo", SectionName.C, "001"),
                       new Student("C002", "Rafi, Demo", SectionName.C),
                       new Student("C003", "Zoya Demo", SectionName.C, "003"));
    }

    // A fresh path for EACH test keeps previous runs and other teams' files safe.
    static Path workFile() throws Exception {
        Path root = Files.createDirectories(Path.of("out", "C09", "work"));
        return Files.createTempDirectory(root, "case-").resolve("students.csv");
    }

    // Compare count, order and all four fields. Student.equals checks seat only!
    // For optional enrolment use Objects.equals. Throw AssertionError on mismatch.
    static void sameStudents(List<Student> expected, List<Student> actual) {
        // TODO Minhal Anjum: Compare all identities and identify the row/field of a mismatch.
        throw new UnsupportedOperationException("TODO: Minhal Anjum");
    }
    public static void main(String[] args) throws Exception {
        if (run() != 0) throw new AssertionError("One or more checks failed");
    }

    public static int run() {
        int failures = 0;
        failures += AssessmentTestRunner.check("R1", "3 exact rows", RepositoryTests::rosterRoundTrip);
        failures += AssessmentTestRunner.check("R2", "duplicate rejected; intact", RepositoryTests::safeDuplicate);
        failures += AssessmentTestRunner.check("R3", "repeatable; empty; negative rejected", RepositoryTests::repeatableData);
        failures += AssessmentTestRunner.check("R4", "200 exact rows", RepositoryTests::streamedFile);
        return failures;
    }

    // R1 | Minhal Anjum | Save sample() via B09, reopen with a new repository for the same path. Compare all four fields and order.
    // Expected: 3 exact rows
    private static String rosterRoundTrip() throws Exception {
        // TODO Minhal Anjum R1: Observe the result; never return the expected text without testing.
        throw new UnsupportedOperationException("TODO: Minhal Anjum R1");
    }

    // R2 | Minhal Anjum | Save a valid roster. Try saving a duplicate seat to that path. Require IllegalArgumentException and unchanged bytes.
    // Expected: duplicate rejected; intact
    private static String safeDuplicate() throws Exception {
        // TODO Minhal Anjum R2: Observe the result; never return the expected text without testing.
        throw new UnsupportedOperationException("TODO: Minhal Anjum R2");
    }

    // R3 | Ibrahim Shamsi | Compare default and seed 352L for three rows by value. Require separate arrays, zero length for 0 and rejection of -1.
    // Expected: repeatable; empty; negative rejected
    private static String repeatableData() throws Exception {
        // TODO Ibrahim Shamsi R3: Observe the result; never return the expected text without testing.
        throw new UnsupportedOperationException("TODO: Ibrahim Shamsi R3");
    }

    // R4 | Ibrahim Shamsi | Stream 200 rows to workFile(). Read via B09; compare to a fresh generator with the same seed, in order.
    // Expected: 200 exact rows
    private static String streamedFile() throws Exception {
        // TODO Ibrahim Shamsi R4: Observe the result; never return the expected text without testing.
        throw new UnsupportedOperationException("TODO: Ibrahim Shamsi R4");
    }
}
