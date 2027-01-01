package test;

import domain.*;
import domain.reflection.*;
import domain.midterm.*;
import domain.project.*;
import pilot.b09.student.CsvStudentRepository;
import pilot.c04.assessment.*;
import java.io.File;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.*;

public final class ServiceTests {
    private ServiceTests() {
    }

    private static final String COURSE = "CS-352";
    private static final String TERM = "2026-Semester-II";
    private static final LocalDateTime START = LocalDateTime.of(2026, 11, 1, 9, 0);
    private static final Schedule SLOT = new Schedule(START, START.plusDays(20));
    private static final Faculty TEACHER = new Faculty("F01", "Demo Teacher", "Lecturer", FacultyType.PERMANENT);

    static Mid mid() {
        return new Mid("A2", COURSE, TERM, SectionName.C, Purpose.SUMMATIVE,
                SLOT, 25, TEACHER, new File("demo-paper.txt"));
    }

    private static ReflectionRecord form(Student student, Reflection activity, String answer) {
        SelfReflection self = new SelfReflection(Map.of(ReflectionQuestion.CONSULTATIONS, answer), "Demo");
        StudentPortfolio portfolio = new StudentPortfolio(student.getSeatNo(), COURSE,
                TERM, "demo/" + student.getSeatNo(), self);
        return new ReflectionRecord(student, activity, portfolio, START.plusDays(1));
    }

    private static AssessmentMatrix buildMatrix(boolean duplicate) throws Exception {
        Path path = RepositoryTests.workFile();
        new CsvStudentRepository(path).save(RepositoryTests.sample());
        List<Student> reloaded = new CsvStudentRepository(path).load();

        Student noor = reloaded.get(0); // C001
        Student rafi = reloaded.get(1); // C002

        Reflection a1 = new Reflection("A1", COURSE, TERM, SectionName.C, Purpose.FORMATIVE, SLOT);
        Mid a2 = mid();
        Project a3 = new Project("A3", COURSE, TERM, SectionName.C, Purpose.SUMMATIVE,
                SLOT, "Project", 20.0, TEACHER, "https://example.invalid/c09-project-brief");

        Team team = new Team("TEAM-C09", List.of(noor, rafi));
        ProjectSubmission submission = new ProjectSubmission(
                a3, team, "https://example.invalid/c09-submission", START.plusDays(10));

        ReflectionRecord noorA1 = form(noor, a1, "None");
        MidtermRecord noorA2 = new MidtermRecord(noor, a2, 0.0, new File("noor-midterm.txt"));
        ProjectRecord noorA3 = new ProjectRecord(noor, submission, Set.of(Contribution.IMPLEMENTATION), 18.0);

        ReflectionRecord rafiA1 = form(rafi, a1, "Once");
        MidtermRecord rafiA2 = new MidtermRecord(rafi, a2, 20.0, new File("rafi-midterm.txt"));
        ProjectRecord rafiA3 = new ProjectRecord(rafi, submission, Set.of(Contribution.DOCUMENTATION), null);

        List<AssessmentRecord> records = new ArrayList<>();
        records.add(noorA1);
        records.add(noorA2);
        records.add(noorA3);
        records.add(rafiA1);
        records.add(rafiA2);
        records.add(rafiA3);
        if (duplicate) {
            records.add(form(noor, a1, "Once")); // new object, same cell
        }
        Collections.reverse(records); // placement must not depend on input order

        List<Assessment> activities = List.of(a1, a2, a3);
        return new AssessmentMatrix(COURSE, TERM, SectionName.C, reloaded, activities, records);
    }

    public static void main(String[] args) throws Exception {
        if (run() != 0)
            throw new AssertionError("One or more checks failed");
    }

    public static int run() {
        int failures = 0;
        failures += AssessmentTestRunner.check("S1", "3x3; 6 placed", ServiceTests::matrixLayout);
        failures += AssessmentTestRunner.check("S2", "duplicate cell rejected", ServiceTests::duplicateCell);
        failures += AssessmentTestRunner.check("S3", "None; Once; missing", ServiceTests::reflectionStates);
        failures += AssessmentTestRunner.check("S4", "0%; 80%; 90%; pending; missing", ServiceTests::markStates);
        return failures;
    }

    private static String matrixLayout() throws Exception {
        AssessmentMatrix matrix = buildMatrix(false);
        if (matrix.rows() != 3 || matrix.cols() != 3) {
            throw new AssertionError("expected 3x3, got " + matrix.rows() + "x" + matrix.cols());
        }
        if (!List.of("C001", "C002", "C003").equals(matrix.getRowIds())) {
            throw new AssertionError("unexpected row IDs: " + matrix.getRowIds());
        }
        if (!List.of("A1", "A2", "A3").equals(matrix.getColumnIds())) {
            throw new AssertionError("unexpected column IDs: " + matrix.getColumnIds());
        }
        int placed = 0;
        for (int r = 0; r < matrix.rows(); r++) {
            for (int c = 0; c < matrix.cols(); c++) {
                AssessmentRecord rec = matrix.get(r, c);
                if (r < 2) {
                    if (rec == null) {
                        throw new AssertionError("missing record at (" + r + "," + c + ")");
                    }
                    String expectedSeat = matrix.getRowIds().get(r);
                    String expectedActivity = matrix.getColumnIds().get(c);
                    if (!expectedSeat.equals(rec.getStudent().getSeatNo())
                            || !expectedActivity.equals(rec.getAssessment().getId())) {
                        throw new AssertionError("wrong record at (" + r + "," + c + "): expected "
                                + expectedSeat + "/" + expectedActivity + ", got "
                                + rec.getStudent().getSeatNo() + "/" + rec.getAssessment().getId());
                    }
                    Class<?> expectedType = (c == 0) ? ReflectionRecord.class
                            : (c == 1) ? MidtermRecord.class
                            : ProjectRecord.class;
                    if (!expectedType.isInstance(rec)) {
                        throw new AssertionError("wrong record type at (" + r + "," + c + "): expected "
                                + expectedType.getSimpleName() + ", got " + rec.getClass().getSimpleName());
                    }
                    placed++;
                } else if (rec != null) {
                    throw new AssertionError("unexpected record for C003 at (" + r + "," + c + ")");
                }
            }
        }
        return matrix.rows() + "x" + matrix.cols() + "; " + placed + " placed";
    }

    private static String duplicateCell() throws Exception {
        buildMatrix(false);
        try {
            buildMatrix(true);
            throw new AssertionError("duplicate cell was accepted");
        } catch (IllegalArgumentException ex) {
            if (ex.getMessage() == null || !ex.getMessage().contains("duplicate cell")) {
                throw new AssertionError("unexpected rejection message: " + ex.getMessage());
            }
            return "duplicate cell rejected";
        }
    }

    private static String reflectionStates() throws Exception {
        AssessmentMatrix matrix = buildMatrix(false);
        ReflectionRecord noorA1 = (ReflectionRecord) matrix.get(0, 0);
        ReflectionRecord rafiA1 = (ReflectionRecord) matrix.get(1, 0);
        String noorAns = noorA1.getPortfolio().getReflection().getAnswer(ReflectionQuestion.CONSULTATIONS);
        String rafiAns = rafiA1.getPortfolio().getReflection().getAnswer(ReflectionQuestion.CONSULTATIONS);
        if (!"None".equals(noorAns) || !"Once".equals(rafiAns)) {
            throw new AssertionError("unexpected consultation answers: " + noorAns + ", " + rafiAns);
        }
        if (matrix.get(2, 0) != null) {
            throw new AssertionError("expected C003/A1 to be missing");
        }
        return noorAns + "; " + rafiAns + "; missing";
    }

    private static String markStates() throws Exception {
        AssessmentMatrix matrix = buildMatrix(false);
        Map<String, Double> expectedPct = Map.of(
                "C001/A2", 100.0 * (0.0 / 25.0),
                "C002/A2", 100.0 * (20.0 / 25.0),
                "C001/A3", 100.0 * (18.0 / 20.0));

        MidtermRecord noorMid = (MidtermRecord) matrix.get(0, 1);
        MidtermRecord rafiMid = (MidtermRecord) matrix.get(1, 1);
        ProjectRecord noorProj = (ProjectRecord) matrix.get(0, 2);
        ProjectRecord rafiProj = (ProjectRecord) matrix.get(1, 2);

        if (Double.compare(noorMid.getObtainedMarks(), 0.0) != 0
                || Double.compare(noorMid.getPercentage(), expectedPct.get("C001/A2")) != 0) {
            throw new AssertionError("C001/A2 mismatch");
        }
        if (Double.compare(rafiMid.getObtainedMarks(), 20.0) != 0
                || Double.compare(rafiMid.getPercentage(), expectedPct.get("C002/A2")) != 0) {
            throw new AssertionError("C002/A2 mismatch");
        }
        if (Double.compare(noorProj.getObtainedMarks(), 18.0) != 0
                || Double.compare(noorProj.getPercentage(), expectedPct.get("C001/A3")) != 0) {
            throw new AssertionError("C001/A3 mismatch");
        }
        if (rafiProj.getObtainedMarks() != null || rafiProj.getPercentage() != null) {
            throw new AssertionError("expected C002/A3 pending (null marks and percentage)");
        }
        if (matrix.get(2, 1) != null || matrix.get(2, 2) != null) {
            throw new AssertionError("expected C003/A2 and C003/A3 to be missing");
        }

        return Math.round(noorMid.getPercentage()) + "%; "
                + Math.round(rafiMid.getPercentage()) + "%; "
                + Math.round(noorProj.getPercentage()) + "%; pending; missing";
    }
}