package domain.midterm;

import domain.Faculty;
import domain.FacultyType;
import domain.SectionName;
import domain.Student;
import domain.reflection.ReflectionMatrixView;
import domain.reflection.ReflectionQuestion;
import domain.reflection.SelfReflection;
import domain.reflection.StudentPortfolio;
import pilot.c04.assessment.Assessment;
import pilot.c04.assessment.AssessmentMatrix;
import pilot.c04.assessment.AssessmentRecord;
import pilot.c04.assessment.Purpose;
import pilot.c04.assessment.Reflection;
import pilot.c04.assessment.ReflectionRecord;
import pilot.c04.assessment.Schedule;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class MidtermDemo {

    private MidtermDemo() {
    }

    public static void main(String[] args) throws IOException {
        testMid();
        testRecord();
        testFiles();
        showMatrix();
        System.out.println("ALL C06 CHECKS PASSED");
    }

    static void check(boolean condition, String label) {
        if (!condition) {
            throw new AssertionError("FAIL: " + label);
        }
        System.out.println("PASS: " + label);
    }

    static void testMid() {
        Faculty teacher = new Faculty("HUMERA_TARIQ", "Humera Tariq",
                "Assistant Professor", FacultyType.PERMANENT);
        Schedule time = new Schedule(
                LocalDateTime.of(2026, 11, 10, 9, 0),
                LocalDateTime.of(2026, 11, 10, 10, 0));
        File paper = new File("out/C06/mid-paper.txt");

        Mid validMid = new Mid("A2", "CS-352", "2026-Semester-II", SectionName.C,
                Purpose.SUMMATIVE, time, 25.0, teacher, paper);
        check("Midterm".equals(validMid.getName()), "Mid getName()");
        check(validMid.getMaximumMarks() == 25.0, "Mid getMaximumMarks()");
        check(validMid.getPreparedBy() == teacher, "Mid getPreparedBy()");
        check(validMid.getQuestionPaper().equals(paper), "Mid getQuestionPaper()");

        Mid fractionalMid = new Mid("A2", "CS-352", "2026-Semester-II", SectionName.C,
                Purpose.SUMMATIVE, time, 12.5, teacher, paper);
        check(fractionalMid.getMaximumMarks() == 12.5, "Mid fractional maximum marks");

        expectBadMid("A2", "CS-352", "2026-Semester-II", SectionName.C, Purpose.SUMMATIVE, time, 0, teacher, paper, "Zero maximumMarks");
        expectBadMid("A2", "CS-352", "2026-Semester-II", SectionName.C, Purpose.SUMMATIVE, time, -5, teacher, paper, "Negative maximumMarks");
        expectBadMid("A2", "CS-352", "2026-Semester-II", SectionName.C, Purpose.SUMMATIVE, time, Double.NaN, teacher, paper, "NaN maximumMarks");
        expectBadMid("A2", "CS-352", "2026-Semester-II", SectionName.C, Purpose.SUMMATIVE, time, Double.POSITIVE_INFINITY, teacher, paper, "Infinite maximumMarks");
        expectBadMid("A2", "CS-352", "2026-Semester-II", SectionName.C, Purpose.SUMMATIVE, time, 25, null, paper, "Null faculty");
        expectBadMid("A2", "CS-352", "2026-Semester-II", SectionName.C, Purpose.SUMMATIVE, time, 25, teacher, null, "Null questionPaper");
        expectBadMid("A2", "CS-352", "2026-Semester-II", SectionName.C, Purpose.SUMMATIVE, time, 25, teacher, new File(""), "Empty questionPaper path new File(\"\")");
        expectBadMid("A2", "CS-352", "2026-Semester-II", SectionName.C, Purpose.SUMMATIVE, time, 25, teacher, new File(" "), "Whitespace-only questionPaper path new File(\" \")");
    }

    private static void expectBadMid(String id, String course, String term, SectionName sec,
                                     Purpose purpose, Schedule time, double maxMarks,
                                     Faculty faculty, File paper, String label) {
        try {
            new Mid(id, course, term, sec, purpose, time, maxMarks, faculty, paper);
            throw new AssertionError("FAIL: " + label + " should be rejected");
        } catch (IllegalArgumentException expected) {
            System.out.println("PASS: Rejected - " + label);
        }
    }

    static void testRecord() {
        Faculty teacher = new Faculty("HUMERA_TARIQ", "Humera Tariq",
                "Assistant Professor", FacultyType.PERMANENT);
        Student affan = new Student("B25110006008", "Affan Rauf", SectionName.C);
        Student otherSec = new Student("B25110006099", "Zain Ali", SectionName.A);
        Schedule time = new Schedule(
                LocalDateTime.of(2026, 11, 10, 9, 0),
                LocalDateTime.of(2026, 11, 10, 10, 0));

        File paper = new File("out/C06/sample-paper.txt");
        File script = new File("out/C06/sample-script.txt");

        Mid mid25 = new Mid("A2", "CS-352", "2026-Semester-II", SectionName.C,
                Purpose.SUMMATIVE, time, 25, teacher, paper);
        Mid mid30 = new Mid("A2", "CS-352", "2026-Semester-II", SectionName.C,
                Purpose.SUMMATIVE, time, 30, teacher, paper);
        Mid mid20 = new Mid("A2", "CS-352", "2026-Semester-II", SectionName.C,
                Purpose.SUMMATIVE, time, 20, teacher, paper);

        MidtermRecord rZero = new MidtermRecord(affan, mid25, 0, script);
        check(rZero.getObtainedMarks() == 0 && rZero.getPercentage() == 0.0, "Zero marks");
        check("Below-Average".equals(rZero.getRating().getLabel()), "0/25 rating");

        MidtermRecord rFull = new MidtermRecord(affan, mid25, 25, script);
        check(rFull.getObtainedMarks() == 25 && rFull.getPercentage() == 100.0, "Full marks");
        check("Excellent".equals(rFull.getRating().getLabel()), "25/25 rating");
        check(script.getPath().equals(rFull.getEvidenceReference()), "Evidence path");

        check("Good".equals(new MidtermRecord(affan, mid25, 18, script).getRating().getLabel()), "18/25 -> Good");
        check("Average".equals(new MidtermRecord(affan, mid30, 18, script).getRating().getLabel()), "18/30 -> Average");
        check("Excellent".equals(new MidtermRecord(affan, mid20, 18, script).getRating().getLabel()), "18/20 -> Excellent");

        check("Excellent".equals(new MidtermRecord(affan, mid20, 17, script).getRating().getLabel()), "17/20 boundary");
        check("Good".equals(new MidtermRecord(affan, mid20, 14, script).getRating().getLabel()), "14/20 boundary");
        check("Average".equals(new MidtermRecord(affan, mid20, 12, script).getRating().getLabel()), "12/20 boundary");
        check("Below-Average".equals(new MidtermRecord(affan, mid20, 11.99, script).getRating().getLabel()), "11.99/20 boundary");

        expectBadRecord(affan, mid25, -1, script, "Negative marks");
        expectBadRecord(affan, mid25, 25.5, script, "Above maximum marks");
        expectBadRecord(affan, mid25, Double.NaN, script, "NaN marks");
        expectBadRecord(affan, mid25, Double.POSITIVE_INFINITY, script, "Infinite marks");
        expectBadRecord(null, mid25, 10, script, "Null student");
        expectBadRecord(affan, null, 10, script, "Null mid");
        expectBadRecord(affan, mid25, 10, null, "Null script");
        expectBadRecord(affan, mid25, 10, new File("  "), "Blank script path");
        expectBadRecord(otherSec, mid25, 10, script, "Section mismatch");
    }

    private static void expectBadRecord(Student s, Mid m, double marks, File f, String label) {
        try {
            new MidtermRecord(s, m, marks, f);
            throw new AssertionError("FAIL: " + label + " should be rejected");
        } catch (IllegalArgumentException expected) {
            System.out.println("PASS: Rejected - " + label);
        }
    }

    static void testFiles() throws IOException {
        Path outRoot = Files.createDirectories(Path.of("out", "C06"));
        File dir = Files.createTempDirectory(outRoot, "files-").toFile();
        File sampleFile = new File(dir, "utf8-note.txt");
        String content = "CS-352 Midterm — UTF-8 check: α, β, ✓";

        ExamFiles.writeNewText(sampleFile, content);
        String readBack = ExamFiles.readText(sampleFile);
        check(content.equals(readBack), "UTF-8 write and read round-trip");

        try {
            ExamFiles.writeNewText(sampleFile, "Overwrite attempt");
            throw new AssertionError("FAIL: Existing file overwrite should be rejected");
        } catch (FileAlreadyExistsException expected) {
            check(content.equals(ExamFiles.readText(sampleFile)), "Overwrite rejected and original text preserved");
        }

        File missingFile = new File(dir, "does-not-exist.txt");
        try {
            ExamFiles.readText(missingFile);
            throw new AssertionError("FAIL: Missing file should throw IOException");
        } catch (NoSuchFileException expected) {
            System.out.println("PASS: Missing file rejected");
        }

        try {
            ExamFiles.writeNewText(null, "abc");
            throw new AssertionError("FAIL: Null file on write should be rejected");
        } catch (IllegalArgumentException expected) {
            System.out.println("PASS: Null file on write rejected");
        }

        try {
            ExamFiles.writeNewText(new File("   "), "abc");
            throw new AssertionError("FAIL: Blank file path on write should be rejected");
        } catch (IllegalArgumentException expected) {
            System.out.println("PASS: Blank file path on write rejected");
        }

        try {
            ExamFiles.writeNewText(new File(dir, "null-text.txt"), null);
            throw new AssertionError("FAIL: Null text on write should be rejected");
        } catch (IllegalArgumentException expected) {
            System.out.println("PASS: Null text on write rejected");
        }

        try {
            ExamFiles.readText(null);
            throw new AssertionError("FAIL: Null file on read should be rejected");
        } catch (IllegalArgumentException expected) {
            System.out.println("PASS: Null file on read rejected");
        }
    }

    static void showMatrix() throws IOException {
        String course = "CS-352";
        String term = "2026-Semester-II";
        SectionName section = SectionName.C;

        Student affan = new Student("B25110006008", "Affan Rauf", section);
        Student aown = new Student("B25110006026", "Aown Ali", section);
        Student abdul = new Student("B25110006004", "Abdul Rehman", section);
        List<Student> students = List.of(affan, aown, abdul);

        Schedule a1Time = new Schedule(
                LocalDateTime.of(2026, 10, 12, 9, 0),
                LocalDateTime.of(2026, 10, 12, 23, 59));
        Reflection a1 = new Reflection("A1", course, term, section, Purpose.FORMATIVE, a1Time);

        Map<ReflectionQuestion, String> affanAns = new EnumMap<>(ReflectionQuestion.class);
        affanAns.put(ReflectionQuestion.CONSULTATIONS, "None");
        affanAns.put(ReflectionQuestion.CODING_STRENGTH, "Positive");
        affanAns.put(ReflectionQuestion.EXPECTED_MIDTERM_GRADE, "B");

        Map<ReflectionQuestion, String> aownAns = new EnumMap<>(ReflectionQuestion.class);
        aownAns.put(ReflectionQuestion.CONSULTATIONS, "Once");
        aownAns.put(ReflectionQuestion.KEY_ISSUE, "Attendance");
        aownAns.put(ReflectionQuestion.READING_HABIT, "Videos");
        aownAns.put(ReflectionQuestion.CODING_STRENGTH, "Struggling");
        aownAns.put(ReflectionQuestion.EXPECTED_MIDTERM_GRADE, "C");

        StudentPortfolio affanForm = new StudentPortfolio(affan.getSeatNo(), course, term,
                "Test form 1 (Affan)", new SelfReflection(affanAns, ""));
        StudentPortfolio aownForm = new StudentPortfolio(aown.getSeatNo(), course, term,
                "Test form 2 (Aown)", new SelfReflection(aownAns, ""));

        Path outRoot = Files.createDirectories(Path.of("out", "C06"));
        File dir = Files.createTempDirectory(outRoot, "matrix-").toFile();
        File paper = new File(dir, "A2_paper.txt");
        File affanScript = new File(dir, affan.getSeatNo() + "_A2.txt");
        File aownScript = new File(dir, aown.getSeatNo() + "_A2.txt");

        ExamFiles.writeNewText(paper, "CS-352 Midterm Paper (A2)");
        ExamFiles.writeNewText(affanScript, "Affan answers for A2");
        ExamFiles.writeNewText(aownScript, "Aown answers for A2");

        Faculty teacher = new Faculty("HUMERA_TARIQ", "Humera Tariq",
                "Assistant Professor", FacultyType.PERMANENT);
        Schedule a2Time = new Schedule(
                LocalDateTime.of(2026, 11, 10, 9, 0),
                LocalDateTime.of(2026, 11, 10, 10, 0));
        Mid a2 = new Mid("A2", course, term, section,
                Purpose.SUMMATIVE, a2Time, 25, teacher, paper);

        MidtermRecord affanMid = new MidtermRecord(affan, a2, 18, affanScript);
        MidtermRecord aownMid = new MidtermRecord(aown, a2, 0, aownScript);

        List<Assessment> activities = List.of(a1, a2);
        ReflectionRecord affanRef = new ReflectionRecord(affan, a1, affanForm, LocalDateTime.of(2026, 10, 12, 10, 30));
        ReflectionRecord aownRef = new ReflectionRecord(aown, a1, aownForm, null);
        List<AssessmentRecord> records = List.of(affanRef, aownRef, affanMid, aownMid);

        AssessmentMatrix matrix = new AssessmentMatrix(course, term, section,
                students, activities, records);

        System.out.println("\n=== C06 Assessment Matrix (A1 + A2) ===");
        for (int r = 0; r < matrix.rows(); r++) {
            Student s = matrix.getStudent(r);
            AssessmentRecord r1 = matrix.get(r, 0);
            AssessmentRecord r2 = matrix.get(r, 1);

            String col1 = (r1 == null) ? "Missing" : "Received; verification pending";
            String col2;
            if (r2 == null) {
                col2 = "Missing";
            } else {
                MidtermRecord mr = (MidtermRecord) r2;
                col2 = String.format("%.0f/%.0f | %.0f%% | %s",
                        mr.getObtainedMarks(), a2.getMaximumMarks(),
                        mr.getPercentage(), mr.getRating().getLabel());
            }
            System.out.println(s.getSeatNo() + " | " + col1 + " | " + col2);
        }

        check(matrix.rows() == 3 && matrix.cols() == 2, "Matrix size is 3 x 2");
        check(matrix.get(0, 0) == affanRef, "Affan A1 record unchanged");
        check(matrix.get(1, 0) == aownRef, "Aown A1 record unchanged");
        check(matrix.get(2, 0) == null, "Abdul A1 is null");

        check(matrix.get(0, 1) == affanMid, "Affan A2 record stored");
        check(matrix.get(1, 1) == aownMid, "Aown A2 record stored");
        check(matrix.get(2, 1) == null, "Abdul A2 is null");

        int a1Col = matrix.getColumnIds().indexOf("A1");
        List<StudentPortfolio> portfolios = new ArrayList<>();
        for (int r = 0; r < matrix.rows(); r++) {
            AssessmentRecord rec = matrix.get(r, a1Col);
            if (rec instanceof ReflectionRecord) {
                portfolios.add(((ReflectionRecord) rec).getPortfolio());
            }
        }
        ReflectionMatrixView detail = new ReflectionMatrixView(course, term,
                matrix.getRowIds(), portfolios);
        check(detail.rows() == 3 && detail.cols() == 6, "A1 detail view is 3 x 6");

        boolean foundNone = false;
        for (int c = 0; c < detail.cols(); c++) {
            if ("None".equals(detail.get(0, c))) {
                foundNone = true;
            }
            check(detail.get(2, c) == null, "Abdul A1 detail cell is null");
        }
        check(foundNone, "Affan A1 'None' answer preserved");
        for (String expected : new String[]{"Positive", "B"}) {
            check(rowHas(detail, 0, expected), "Affan A1 answer preserved: " + expected);
        }
        for (String expected : new String[]{"Once", "Attendance", "Videos", "Struggling", "C"}) {
            check(rowHas(detail, 1, expected), "Aown A1 answer preserved: " + expected);
        }
    }

    private static boolean rowHas(ReflectionMatrixView view, int row, String value) {
        for (int c = 0; c < view.cols(); c++) {
            if (value.equals(view.get(row, c))) {
                return true;
            }
        }
        return false;
    }
}