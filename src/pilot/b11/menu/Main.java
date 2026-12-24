package pilot.b11.menu;

import java.util.Scanner;
import pilot.b08.report.AssessmentViewer;
import pilot.b08.report.DemoData;
import pilot.c04.assessment.AssessmentMatrix;

/**
 * Supplied stage 2 launcher. Use the reviewed viewer from integration (issue #16).
 * This demo uses one matrix. A1 uses reflection code. A2-A4 are sample records.
 */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        AssessmentMatrix matrix = DemoData.createAssessmentMatrix();
        AssessmentViewer viewer = new AssessmentViewer(matrix);
        DemoData.registerFormatters(viewer);
        var menu = new AssessmentMenuController(matrix, viewer);
        menu.run(new Scanner(System.in), System.out);
    }
}
