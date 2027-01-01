package test;

import domain.*;
import pilot.b09.student.*;
import testdata.SyntheticDataGenerator;
import java.nio.file.*;
import java.util.*;

public final class RepositoryTests {
    private RepositoryTests() {
    }

    static List<Student> sample() {
        return List.of(new Student("C001", "Noor Demo", SectionName.C, "001"),
                new Student("C002", "Rafi, Demo", SectionName.C),
                new Student("C003", "Zoya Demo", SectionName.C, "003"));
    }

    static Path workFile() throws Exception {
        Path root = Files.createDirectories(Path.of("out", "C09", "work"));
        return Files.createTempDirectory(root, "case-").resolve("students.csv");
    }

    static void sameStudents(List<Student> expected, List<Student> actual) {
        if (expected == null || actual == null) {
            throw new AssertionError("student list is null");
        }
        if (expected.size() != actual.size()) {
            throw new AssertionError("row count mismatch: expected "
                    + expected.size() + " but got " + actual.size());
        }
        for (int i = 0; i < expected.size(); i++) {
            Student e = expected.get(i);
            Student a = actual.get(i);
            if (!Objects.equals(e.getSeatNo(), a.getSeatNo())) {
                throw new AssertionError("row " + i + " seatNo mismatch: expected "
                        + e.getSeatNo() + " but got " + a.getSeatNo());
            }
            if (!Objects.equals(e.getName(), a.getName())) {
                throw new AssertionError("row " + i + " name mismatch: expected "
                        + e.getName() + " but got " + a.getName());
            }
            if (e.getSectionName() != a.getSectionName()) {
                throw new AssertionError("row " + i + " sectionName mismatch: expected "
                        + e.getSectionName() + " but got " + a.getSectionName());
            }
            if (!Objects.equals(e.getEnrolmentNo(), a.getEnrolmentNo())) {
                throw new AssertionError("row " + i + " enrolmentNo mismatch: expected "
                        + e.getEnrolmentNo() + " but got " + a.getEnrolmentNo());
            }
        }
    }

    public static void main(String[] args) throws Exception {
        if (run() != 0)
            throw new AssertionError("One or more checks failed");
    }

    public static int run() {
        int failures = 0;
        failures += AssessmentTestRunner.check("R1", "3 exact rows", RepositoryTests::rosterRoundTrip);
        failures += AssessmentTestRunner.check("R2", "duplicate rejected; intact", RepositoryTests::safeDuplicate);
        failures += AssessmentTestRunner.check("R3", "repeatable; empty; negative rejected",
                RepositoryTests::repeatableData);
        failures += AssessmentTestRunner.check("R4", "200 exact rows", RepositoryTests::streamedFile);
        return failures;
    }

    private static String rosterRoundTrip() throws Exception {
        List<Student> expected = sample();
        Path path = workFile();
        StudentRepository writer = new CsvStudentRepository(path);
        writer.save(expected);

        StudentRepository reader = new CsvStudentRepository(path);
        List<Student> actual = reader.load();
        sameStudents(expected, actual);
        return actual.size() + " exact rows";
    }

    private static String safeDuplicate() throws Exception {
        List<Student> valid = sample();
        Path path = workFile();
        StudentRepository repo = new CsvStudentRepository(path);
        repo.save(valid);
        byte[] before = Files.readAllBytes(path);

        List<Student> withDuplicate = new ArrayList<>(valid);
        withDuplicate.add(new Student("C001", "Duplicate Demo", SectionName.C, "099"));

        boolean rejected = false;
        try {
            repo.save(withDuplicate);
        } catch (IllegalArgumentException ex) {
            rejected = true;
        }
        if (!rejected) {
            throw new AssertionError("duplicate seat save was accepted");
        }
        byte[] after = Files.readAllBytes(path);
        if (!Arrays.equals(before, after)) {
            throw new AssertionError("file bytes changed after rejected duplicate save");
        }
        return "duplicate rejected; intact";
    }

    private static String repeatableData() throws Exception {
        Student[] first = new SyntheticDataGenerator().generateStudents(3);
        Student[] second = new SyntheticDataGenerator(352L).generateStudents(3);
        if (first == second) {
            throw new AssertionError("generator returned the same array reference");
        }
        sameStudents(Arrays.asList(first), Arrays.asList(second));

        Student[] empty = new SyntheticDataGenerator(352L).generateStudents(0);
        if (empty.length != 0) {
            throw new AssertionError("expected length 0, got " + empty.length);
        }

        boolean rejectedNegative = false;
        try {
            new SyntheticDataGenerator(352L).generateStudents(-1);
        } catch (IllegalArgumentException ex) {
            rejectedNegative = true;
        }
        if (!rejectedNegative) {
            throw new AssertionError("negative count was accepted");
        }
        return "repeatable; empty; negative rejected";
    }

    private static String streamedFile() throws Exception {
        Path path = workFile();
        new SyntheticDataGenerator(352L).writeStudents(path, 200);
        List<Student> loaded = new CsvStudentRepository(path).load();
        List<Student> expected = Arrays.asList(new SyntheticDataGenerator(352L).generateStudents(200));
        sameStudents(expected, loaded);
        return loaded.size() + " exact rows";
    }
}
