package pilot.b08.report;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import pilot.c04.assessment.AssessmentMatrix;

/** Supplied B08 driver. DemoData.java and RecordFormatter.java are supplied too. */
public final class Main {
    public static void main(String[] args) throws IOException {
        // Choose csv or txt. Example: java -cp out/B08 pilot.b08.report.Main txt
        String fileFormat = args.length == 0 ? "csv" : args[0];
        if (args.length > 1 || !(fileFormat.equals("csv") || fileFormat.equals("txt"))) {
            throw new IllegalArgumentException("Choose csv or txt");
        }

        // DemoData contains the longer setup. Its A2-A4 records are test doubles.
        AssessmentMatrix assessmentMatrix = DemoData.createAssessmentMatrix();
        AssessmentViewer assessmentViewer = new AssessmentViewer(assessmentMatrix);
        DemoData.registerFormatters(assessmentViewer);

        // Every activity supplied by the matrix appears: A1, A2, A3, A4 here.
        System.out.println("CS-352 | 2026-Semester-II | Section B | TEST DATA");
        ReportTable allActivities = assessmentViewer.allActivities();
        assessmentViewer.display(allActivities);

        // Selection changes the report only; order follows the teacher's choice.
        ReportTable selectedActivities = assessmentViewer.selectedActivities(List.of("A3", "A1"));
        assessmentViewer.display(selectedActivities);

        // Opening A1 shows its six questions; it does not expand overview columns.
        ReportTable reflectionAnswers = assessmentViewer.reflectionAnswers("A1");
        assessmentViewer.display(reflectionAnswers);

        // Export the currently chosen report. Here the teacher chooses all activities.
        ReportTable reportToSave = allActivities;
        ReportWriter reportWriter;
        if (fileFormat.equals("csv")) {
            reportWriter = new CsvReportWriter();
        } else {
            reportWriter = new TextReportWriter();
        }
        Files.createDirectories(Path.of("reports"));
        Path destination = Path.of("reports", "CS352_2026_SemesterII_B_overview." + fileFormat);
        reportWriter.write(destination, reportToSave);
        System.out.println("Saved: " + destination);
    }
}

    

