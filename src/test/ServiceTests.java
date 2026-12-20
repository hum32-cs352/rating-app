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

/** Integration tests of existing public operations. No production service is needed. */
public final class ServiceTests {
    private ServiceTests() { }
    private static final String COURSE = "CS-352";
    private static final String TERM = "2026-Semester-II";
    private static final LocalDateTime START = LocalDateTime.of(2026, 11, 1, 9, 0);
    private static final Schedule SLOT = new Schedule(START, START.plusDays(20));
    private static final Faculty TEACHER =
        new Faculty("F01", "Demo Teacher", "Lecturer", FacultyType.PERMANENT);

    // Supplied examples: make each activity once; use that SAME object in its records.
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

    // Sabeeh: save RepositoryTests.sample() to workFile() and reload via a NEW B09
    // repository. Build records for the reloaded students, not the originals.
    // Make A1 Reflection, A2 mid(), A3 Project (max 20). Same COURSE, TERM and C.
    // C001: form(...,"None"), midterm 0/25, project 18.0/20.
    // C002: form(...,"Once"), midterm 20/25, project submitted with null marks.
    // C003: NO records. Use one C07 team and one submission for C001 and C002;
    // give each a nonempty Set<Contribution>. Use invented file references.
    // If duplicate is true append the very same C001/A1 record a second time.
    // Return a new AssessmentMatrix built with the reloaded roster in seat order.
    private static AssessmentMatrix buildMatrix(boolean duplicate) throws Exception {
        // TODO Sabeeh Rizvi: Build the shared 3 x 3 fixture. Use the public APIs in the guide.
        throw new UnsupportedOperationException("TODO: Sabeeh Rizvi");
    }

    // S1, S3 and S4 use buildMatrix(false). For S2, first confirm that this succeeds,
    // then call buildMatrix(true) and catch only the intended duplicate-cell rejection.
    // For S4 build an independent Map<String, Double> of expected percentages.
    public static void main(String[] args) throws Exception {
        if (run() != 0) throw new AssertionError("One or more checks failed");
    }

    public static int run() {
        int failures = 0;
        failures += AssessmentTestRunner.check("S1", "3x3; 6 placed", ServiceTests::matrixLayout);
        failures += AssessmentTestRunner.check("S2", "duplicate cell rejected", ServiceTests::duplicateCell);
        failures += AssessmentTestRunner.check("S3", "None; Once; missing", ServiceTests::reflectionStates);
        failures += AssessmentTestRunner.check("S4", "0%; 80%; 90%; pending; missing", ServiceTests::markStates);
        return failures;
    }

    // S1 | Sabeeh Rizvi | Check 3 rows, 3 columns, IDs C001/C002/C003 and A1/A2/A3 in order, and six correctly placed records.
    // Expected: 3x3; 6 placed
    private static String matrixLayout() throws Exception {
        // TODO Sabeeh Rizvi S1: Observe the result; never return the expected text without testing.
        throw new UnsupportedOperationException("TODO: Sabeeh Rizvi S1");
    }

    // S2 | Sabeeh Rizvi | Confirm a valid matrix builds. Repeat C001/A1 in the input list. C04 must reject that duplicate cell.
    // Expected: duplicate cell rejected
    private static String duplicateCell() throws Exception {
        // TODO Sabeeh Rizvi S2: Observe the result; never return the expected text without testing.
        throw new UnsupportedOperationException("TODO: Sabeeh Rizvi S2");
    }

    // S3 | Filzah Tajammul | Read CONSULTATIONS via getPortfolio().getReflection().getAnswer(...). Check C003 has no A1 record.
    // Expected: None; Once; missing
    private static String reflectionStates() throws Exception {
        // TODO Filzah Tajammul S3: Observe the result; never return the expected text without testing.
        throw new UnsupportedOperationException("TODO: Filzah Tajammul S3");
    }

    // S4 | Filzah Tajammul | Check raw 0, 20, 18 and 0%, 80%, 90% independently. Require C002/A3 record with null marks and percentage, C003/A2 and A3 absent.
    // Expected: 0%; 80%; 90%; pending; missing
    private static String markStates() throws Exception {
        // TODO Filzah Tajammul S4: Observe the result; never return the expected text without testing.
        throw new UnsupportedOperationException("TODO: Filzah Tajammul S4");
    }
}
