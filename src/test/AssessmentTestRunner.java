package test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

/** C09 entry point. Keep the shared check method and all twelve case IDs. */
public final class AssessmentTestRunner {
    private AssessmentTestRunner() { }
    private static final List<String> rows = new ArrayList<>();
    private static final List<String> failedIds = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        rows.clear();
        failedIds.clear();
        String commit = args.length == 0 ? "LOCAL" : args[0];
        int failures = DomainTests.run();
        failures += RepositoryTests.run();
        failures += ServiceTests.run();
        finish(commit, failures);
    }

    // Supplied comparator. A case returns a short observation. Throw AssertionError with
    // the actual value when a condition is false. Catch expected exceptions INSIDE a case.
    // This helper records unrelated exceptions as FAIL and lets the next case run.
    static int check(String id, String expected, Callable<String> observation) {
        String actual;
        boolean threw = false;
        try {
            actual = observation.call();
        } catch (Exception | AssertionError error) {
            threw = true;
            actual = error.getClass().getSimpleName() + ": " + error.getMessage();
        }
        boolean ok = !threw && expected.equals(actual);
        if (!ok) failedIds.add(id);
        String line = id + " | expected: " + expected + " | actual: " + actual
                + " | " + (ok ? "PASS" : "FAIL");
        rows.add(line);
        System.out.println(line);
        return ok ? 0 : 1;
    }

    // Ebad: check each ID D1-D4, R1-R4, S1-S4 occurs exactly once. Validate that
    // failures equals failedIds.size(). Print "PASS n | FAIL m | TOTAL t".
    // Call writeReport EVEN IF a check failed, then throw AssertionError on any
    // failure, omitted/duplicate case or inconsistent counts. Only a clean run exits 0.
    private static void finish(String commit, int failures) throws IOException {
        // TODO Syed Ebad: Validate coverage, compute totals, call writeReport, then signal failure.
        throw new UnsupportedOperationException("TODO: Syed Ebad");
    }

    // Huzaifa: replace out/C09/observed_output.txt in UTF-8 each time.
    // Include testedCommit, java.version, all rows in order, totals and failedIds.
    // Never type in a commit hash or a result. The launcher supplies the commit.
    private static void writeReport(String commit, String totals) throws IOException {
        // TODO Huzaifa Baig: Generate a report from this run, including failures.
        throw new UnsupportedOperationException("TODO: Huzaifa Baig");
    }
}
