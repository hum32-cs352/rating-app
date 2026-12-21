package pilot.b08.report;

import java.util.Arrays;
import java.util.Collections;

public class AssessmentViewerValidationCheck {

    private static int passed = 0;
    private static int total = 0;

    private static void expectIllegalArgument(
            String testName, Runnable test) {

        total++;

        try {
            test.run();
            System.out.println("FAIL: " + testName
                    + " - exception was not thrown");
        } catch (IllegalArgumentException e) {
            passed++;
            System.out.println("PASS: " + testName);
        } catch (Exception e) {
            System.out.println("FAIL: " + testName
                    + " - unexpected exception: " + e);
        }
    }

    private static void expectIllegalState(
            String testName, Runnable test) {

        total++;

        try {
            test.run();
            System.out.println("FAIL: " + testName
                    + " - exception was not thrown");
        } catch (IllegalStateException e) {
            passed++;
            System.out.println("PASS: " + testName);
        } catch (Exception e) {
            System.out.println("FAIL: " + testName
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

        expectIllegalArgument("Null AssessmentMatrix",
                () -> new AssessmentViewer(null));

        AssessmentViewer viewer =
                new AssessmentViewer(
                        DemoData.createAssessmentMatrix());

        expectIllegalArgument("Null formatter",
                () -> viewer.addFormatter(null));

        expectIllegalArgument("Null selection list",
                () -> viewer.selectedActivities(null));

        ReportTable emptySelection =
                viewer.selectedActivities(Collections.emptyList());

        check("Empty selection is allowed",
                emptySelection.getHeadings().length == 2
                && emptySelection.getHeadings()[0].equals("Seat number")
                && emptySelection.getHeadings()[1].equals("Name"));

        expectIllegalArgument("Duplicate activity IDs",
                () -> viewer.selectedActivities(
                        Arrays.asList("A1", "A1")));

        expectIllegalArgument("Unknown activity ID",
                () -> viewer.selectedActivities(
                        Collections.singletonList("A99")));

        expectIllegalArgument("Null activity ID",
                () -> viewer.selectedActivities(
                        Arrays.asList("A1", null)));

        AssessmentViewer nullFormatterViewer =
                new AssessmentViewer(
                        DemoData.createAssessmentMatrix());

        nullFormatterViewer.addFormatter(new RecordFormatter() {
            public boolean supports(
                    pilot.c04.assessment.AssessmentRecord record) {
                return true;
            }

            public String format(
                    pilot.c04.assessment.AssessmentRecord record) {
                return null;
            }
        });

        expectIllegalState("Formatter returns null",
                () -> nullFormatterViewer.allActivities());

        AssessmentViewer blankFormatterViewer =
                new AssessmentViewer(
                        DemoData.createAssessmentMatrix());

        blankFormatterViewer.addFormatter(new RecordFormatter() {
            public boolean supports(
                    pilot.c04.assessment.AssessmentRecord record) {
                return true;
            }

            public String format(
                    pilot.c04.assessment.AssessmentRecord record) {
                return "   ";
            }
        });

        expectIllegalState("Formatter returns blank output",
                () -> blankFormatterViewer.allActivities());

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

        check("Unsupported record display message",
                unavailableFound);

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

        check("Null reflection answers are preserved",
                nullAnswerFound);

        System.out.println("\nPassed: " + passed + "/" + total);

        if (passed != total) {
            throw new AssertionError(
                    "AssessmentViewer validation failed: "
                    + passed + "/" + total);
        }
    }
}
