package pilot.b08.report;

import java.util.Arrays;
import java.util.Collections;

import pilot.c04.assessment.AssessmentMatrix;
import pilot.c04.assessment.AssessmentRecord;

public final class AssessmentViewerValidationCheck {

    private static int passed = 0;
    private static int total = 0;

    private static void expectIllegalArgument(
            String testName, Runnable test) {

        total++;

        try {
            test.run();

            System.out.println(
                    "FAIL: " + testName
                    + " - exception was not thrown");

        } catch (IllegalArgumentException e) {
            passed++;
            System.out.println("PASS: " + testName);

        } catch (Exception e) {
            System.out.println(
                    "FAIL: " + testName
                    + " - unexpected exception: " + e);
        }
    }

    private static void expectIllegalState(
            String testName, Runnable test) {

        total++;

        try {
            test.run();

            System.out.println(
                    "FAIL: " + testName
                    + " - exception was not thrown");

        } catch (IllegalStateException e) {
            passed++;
            System.out.println("PASS: " + testName);

        } catch (Exception e) {
            System.out.println(
                    "FAIL: " + testName
                    + " - unexpected exception: " + e);
        }
    }

    private static void check(
            String testName, boolean condition) {

        total++;

        if (condition) {
            passed++;
            System.out.println("PASS: " + testName);
        } else {
            System.out.println("FAIL: " + testName);
        }
    }

    public static void main(String[] args) {

        // 1. Null AssessmentMatrix
        expectIllegalArgument(
                "Null AssessmentMatrix",
                () -> new AssessmentViewer(null));

        // Create one matrix for the remaining tests
        AssessmentMatrix matrix =
                DemoData.createAssessmentMatrix();

        AssessmentViewer viewer =
                new AssessmentViewer(matrix);

        // 2. Null formatter
        expectIllegalArgument(
                "Null formatter",
                () -> viewer.addFormatter(null));

        // 3. Null selection list
        expectIllegalArgument(
                "Null selection list",
                () -> viewer.selectedActivities(null));

        // 4 and 5. Empty selection validation
        ReportTable emptySelection =
                viewer.selectedActivities(
                        Collections.emptyList());

        check(
                "Empty selection is allowed",
                emptySelection.getRows().length == matrix.rows());

        check(
                "Empty selection has correct headings",
                emptySelection.getHeadings().length == 2
                && "Seat number".equals(
                        emptySelection.getHeadings()[0])
                && "Name".equals(
                        emptySelection.getHeadings()[1]));

        // 6. Duplicate activity IDs
        expectIllegalArgument(
                "Duplicate activity IDs",
                () -> viewer.selectedActivities(
                        Arrays.asList("A1", "A1")));

        // 7. Unknown activity ID
        expectIllegalArgument(
                "Unknown activity ID",
                () -> viewer.selectedActivities(
                        Collections.singletonList("A99")));

        // 8. Null activity ID
        expectIllegalArgument(
                "Null activity ID",
                () -> viewer.selectedActivities(
                        Arrays.asList("A1", null)));

        // 9. Formatter returns null
        AssessmentViewer nullFormatterViewer =
                new AssessmentViewer(matrix);

        nullFormatterViewer.addFormatter(
                new RecordFormatter() {

                    @Override
                    public boolean supports(
                            AssessmentRecord record) {
                        return true;
                    }

                    @Override
                    public String format(
                            AssessmentRecord record) {
                        return null;
                    }
                });

        expectIllegalState(
                "Formatter returns null",
                () -> nullFormatterViewer.allActivities());

        // 10. Formatter returns blank output
        AssessmentViewer blankFormatterViewer =
                new AssessmentViewer(matrix);

        blankFormatterViewer.addFormatter(
                new RecordFormatter() {

                    @Override
                    public boolean supports(
                            AssessmentRecord record) {
                        return true;
                    }

                    @Override
                    public String format(
                            AssessmentRecord record) {
                        return "   ";
                    }
                });

        expectIllegalState(
                "Formatter returns blank output",
                () -> blankFormatterViewer.allActivities());

        // 11. Unsupported record display message
        ReportTable unsupported =
                viewer.allActivities();

        boolean unavailableFound = false;

        for (String[] row : unsupported.getRows()) {
            for (int c = 2; c < row.length; c++) {
                if ("Display format unavailable".equals(row[c])) {
                    unavailableFound = true;
                }
            }
        }

        check(
                "Unsupported record display message",
                unavailableFound);

        // 12. Null reflection answers are preserved
        ReportTable reflection =
                viewer.reflectionAnswers("A1");

        boolean nullAnswerFound = false;

        for (String[] row : reflection.getRows()) {
            for (int c = 2; c < row.length; c++) {
                if (row[c] == null) {
                    nullAnswerFound = true;
                }
            }
        }

        check(
                "Null reflection answers are preserved",
                nullAnswerFound);

        // 13. display() must not add an extra blank line
        ReportTable overview = viewer.allActivities();
        java.io.PrintStream originalOut = System.out;
        java.io.ByteArrayOutputStream captured =
                new java.io.ByteArrayOutputStream();

        try {
            System.setOut(new java.io.PrintStream(captured, true,
                    java.nio.charset.StandardCharsets.UTF_8));
            viewer.display(overview);
        } finally {
            System.setOut(originalOut);
        }

        check(
                "display() prints toText() with no extra blank line",
                captured.toString(java.nio.charset.StandardCharsets.UTF_8)
                        .equals(overview.toText()));

        // Final result
        System.out.println();

        System.out.println(
                "AssessmentViewer Validation: "
                + passed + "/" + total);

        if (passed != total) {
            throw new AssertionError(
                    "AssessmentViewer validation failed: "
                    + passed + "/" + total);
        }

        System.out.println(
                "ALL ASSESSMENT VIEWER CHECKS PASSED");
    }
}
