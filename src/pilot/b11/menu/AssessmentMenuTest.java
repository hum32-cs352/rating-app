package pilot.b11.menu;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;
import pilot.b08.report.AssessmentViewer;
import pilot.b08.report.CsvReportWriter;
import pilot.b08.report.DemoData;
import pilot.c04.assessment.AssessmentMatrix;
/**
 * Khubaib: run scripted sessions with a Scanner and a PrintStream over a
 * ByteArrayOutputStream. Use the real viewer. Keep synthetic test exports in a
 * fresh temporary directory under out/B11. Compare actual file contents, not
 * just file existence. See UML tab 3 for the required cases.
 *
 * run_menu.bat test supplies the full Git commit as args[0]. Generate a UTF-8
 * handoff/B11/test-results.txt with testedCommit, java.version, inputs, expected
 * versus actual outcomes and PASS/FAIL totals. Finish the report before failing
 * if any case failed. Do not print a passing result without running the checks.
 */
public final class AssessmentMenuTest {
    private AssessmentMenuTest() { }

    public static void main(String[] args) throws Exception {
        AssessmentMatrix matrix = DemoData.createAssessmentMatrix();
        AssessmentViewer viewer = new AssessmentViewer(matrix);
        DemoData.registerFormatters(viewer);

        Files.createDirectories(Path.of("out", "B11"));
        Path dir = Files.createTempDirectory(Path.of("out", "B11"), "test");

        String all = viewer.allActivities().toText();
        String selected = viewer.selectedActivities(List.of("A3", "A1")).toText();
        String answers = viewer.reflectionAnswers("A1").toText();

        has("1 shows all", session(matrix, viewer, "1\n0\n"), all);
        has("2 keeps order", session(matrix, viewer, "2\nA3,A1\n0\n"), selected);
        has("3 answers", session(matrix, viewer, "3\nA1\n0\n"), answers);
        has("3 rejects A2", session(matrix, viewer, "3\nA2\n0\n"), "not a Reflection");
        for (String choice : new String[] {"4", "5", "6"}) {
            has(choice + " before report", session(matrix, viewer, choice + "\n0\n"),
                    "Display a report first.");
        }
        String recovered = session(matrix, viewer, "3\nA1\n2\nA9\n6\n0\n");
        has("bad ID explained", recovered, "Unknown activity ID: A9");
        check("last report kept", "true",
                String.valueOf(recovered.indexOf(answers) != recovered.lastIndexOf(answers)));

        Path csv = dir.resolve("sel.csv");
        Path txt = dir.resolve("answers.txt");
        has("save CSV", session(matrix, viewer, "2\nA3,A1\n4\n" + csv + "\n0\n"),
                "Saved: " + csv);
        has("save TXT", session(matrix, viewer, "3\nA1\n5\n" + txt + "\n0\n"),
                "Saved: " + txt);
        Path reference = dir.resolve("reference.csv");
        new CsvReportWriter().write(reference,
                viewer.selectedActivities(List.of("A3", "A1")));
        check("CSV content", Files.readString(reference), Files.readString(csv));
        check("TXT content", answers, Files.readString(txt));

        String again = session(matrix, viewer, "1\n5\n" + txt + "\n0\n");
        has("refuse overwrite", again, "already exists");
        check("file unchanged", answers, Files.readString(txt));

        Path blocker = Files.createFile(dir.resolve("blocker"));
        Path retry = dir.resolve("retry.txt");
        String failure = session(matrix, viewer, "1\n5\n" + blocker.resolve("x.txt")
                + "\n5\n" + retry + "\n0\n");
        has("write failure explained", failure, "could not save");
        check("no false Saved", "false",
                String.valueOf(failure.contains("Saved: " + blocker)));
        check("retry works", all, Files.readString(retry));

        for (String exit : new String[] {"0\n", "", "2\n0\n", "2\n", "3\n0\n", "3\n",
                "1\n4\n0\n", "1\n4\n", "1\n5\n0\n", "1\n5\n"}) {
            session(matrix, viewer, exit);
            check("exit on " + exit.replace("\n", "<enter>"), "returned", "returned");
        }
        rejects("null matrix", () -> new AssessmentMenuController(null, viewer));
        rejects("null viewer", () -> new AssessmentMenuController(matrix, null));
        AssessmentMenuController menu = new AssessmentMenuController(matrix, viewer);
        rejects("null keyboard", () -> menu.run(null, System.out));
        rejects("null screen", () -> menu.run(new Scanner(""), null));

        String commit = args.length > 0 ? args[0] : "not supplied";
        String report = "testedCommit: " + commit + "\n"
                + "java.version: " + System.getProperty("java.version") + "\n"
                + log + "PASS " + passed + ", FAIL " + failed + "\n";
        Files.createDirectories(Path.of("handoff", "B11"));
        Files.writeString(Path.of("handoff", "B11", "test-results.txt"), report);
        System.out.print(report);
        if (failed > 0) {
            throw new AssertionError(failed + " menu checks failed");
        }
    }

    private static final StringBuilder log = new StringBuilder();
    private static int passed;
    private static int failed;

    private static String session(AssessmentMatrix matrix, AssessmentViewer viewer,
            String input) {
        log.append("input: ").append(input.replace("\n", "<enter>")).append('\n');
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream screen = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        new AssessmentMenuController(matrix, viewer).run(new Scanner(input), screen);
        return bytes.toString(StandardCharsets.UTF_8);
    }

    private static void has(String name, String output, String expected) {
        record(name, "output contains " + expected,
                output.contains(expected) ? "found" : output, output.contains(expected));
    }

    private static void check(String name, String expected, String actual) {
        record(name, expected, actual, expected.equals(actual));
    }

    private static void rejects(String name, Runnable action) {
        try {
            action.run();
            check(name, "REJECTED", "accepted");
        } catch (IllegalArgumentException e) {
            check(name, "REJECTED", "REJECTED");
        }
    }

    private static void record(String name, String expected, String actual, boolean ok) {
        if (ok) {
            passed++;
        } else {
            failed++;
        }
        log.append(ok ? "PASS " : "FAIL ").append(name).append(" | expected: ")
                .append(expected).append(" | actual: ").append(actual).append('\n');
    }
}
