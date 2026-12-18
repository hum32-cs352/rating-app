
package pilot.b08.report;

import java.util.Arrays;
import java.util.Collections;

public class AssessmentViewerValidationCheck {

    private static int passed = 0;

    private static void expectIllegalArgument(
            String testName, Runnable test) {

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

    public static void main(String[] args) {

        expectIllegalArgument("Null AssessmentMatrix",
                () -> new AssessmentViewer(null));

        AssessmentViewer viewer =
                new AssessmentViewer(DemoData.createAssessmentMatrix());

        expectIllegalArgument("Null formatter",
                () -> viewer.addFormatter(null));

        expectIllegalArgument("Null selection list",
                () -> viewer.selectedActivities(null));

        expectIllegalArgument("Empty selection",
                () -> viewer.selectedActivities(
                        Collections.emptyList()));

        expectIllegalArgument("Duplicate activity IDs",
                () -> viewer.selectedActivities(
                        Arrays.asList("A1", "A1")));

        expectIllegalArgument("Unknown activity ID",
                () -> viewer.selectedActivities(
                        Collections.singletonList("A99")));

        expectIllegalArgument("Null activity ID",
                () -> viewer.selectedActivities(
                        Arrays.asList("A1", null)));

        System.out.println("\nPassed: " + passed + "/7");
    }
}
