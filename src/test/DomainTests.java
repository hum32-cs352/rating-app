package test;

import domain.*;
import domain.midterm.*;
import domain.project.Team;
import domain.reflection.*;
import java.io.File;
import java.util.*;

public final class DomainTests {
    private DomainTests() { }
    // Supplied tools: RepositoryTests.sample() gives three new students.
    // ServiceTests.mid() gives a midterm with maximum 25. Use new File("demo.txt")
    // as an invented answer-script reference. This does not require a physical file.
    // For rejection checks catch only IllegalArgumentException, never Exception.
    public static void main(String[] args) throws Exception {
        if (run() != 0) throw new AssertionError("One or more checks failed");
    }

    public static int run() {
        int failures = 0;
        failures += AssessmentTestRunner.check("D1", "IllegalArgumentException", DomainTests::blankSeat);
        failures += AssessmentTestRunner.check("D2", "zero kept; 26 rejected", DomainTests::midtermBounds);
        failures += AssessmentTestRunner.check("D3", "None", DomainTests::answerCopy);
        failures += AssessmentTestRunner.check("D4", "C001; read-only", DomainTests::teamCopy);
        return failures;
    }

    // D1 | Hamza Kashif | Construct a Student with a whitespace-only seat, valid name and section C.
    // Expected: IllegalArgumentException
    private static String blankSeat() throws Exception {
        // TODO Hamza Kashif D1: Observe the result; never return the expected text without testing.
        throw new UnsupportedOperationException("TODO: Hamza Kashif D1");
    }

    // D2 | Hamza Kashif | For the same student and Mid, check 0/25 is stored as zero, then try 26/25.
    // Expected: zero kept; 26 rejected
    private static String midtermBounds() throws Exception {
        // TODO Hamza Kashif D2: Observe the result; never return the expected text without testing.
        throw new UnsupportedOperationException("TODO: Hamza Kashif D2");
    }

    // D3 | Musfirah Owais | Set CONSULTATIONS to None. Build SelfReflection. Mutate the source map to Once; read the stored answer.
    // Expected: None
    private static String answerCopy() throws Exception {
        // TODO Musfirah Owais D3: Observe the result; never return the expected text without testing.
        throw new UnsupportedOperationException("TODO: Musfirah Owais D3");
    }

    // D4 | Musfirah Owais | Build Team from Arrays.asList(array). Replace array[0]. Check original seat and that getMembers().clear() is refused.
    // Expected: C001; read-only
    private static String teamCopy() throws Exception {
        // TODO Musfirah Owais D4: Observe the result; never return the expected text without testing.
        throw new UnsupportedOperationException("TODO: Musfirah Owais D4");
    }
}
