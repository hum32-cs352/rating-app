
package pilot.b08.report;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import pilot.c04.assessment.AssessmentMatrix;

public final class IntegratedReportDemo {

    public static void main(String[] args) throws IOException {

        AssessmentMatrix matrix = DemoData.createAssessmentMatrix();

        AssessmentViewer viewer = new AssessmentViewer(matrix);
        DemoData.registerFormatters(viewer);

        ReportTable overview = viewer.allActivities();

        ReportTable selected =
                viewer.selectedActivities(List.of("A3", "A1"));

        ReportTable reflection =
                viewer.reflectionAnswers("A1");

        Files.createDirectories(Path.of("reports"));

        Path outputDirectory =
                Files.createTempDirectory(
                        Path.of("reports"),
                        "B08-integrated-");

        exportAndVerify("overview", overview, outputDirectory);
        exportAndVerify("selected", selected, outputDirectory);
        exportAndVerify("reflection", reflection, outputDirectory);

        System.out.println();
        System.out.println("ALL SIX EXPORTS VERIFIED");
        System.out.println("Output directory: " + outputDirectory);
    }

    private static void exportAndVerify(
            String name,
            ReportTable table,
            Path outputDirectory) throws IOException {

        Path csv = outputDirectory.resolve(name + ".csv");
        Path txt = outputDirectory.resolve(name + ".txt");

        new CsvReportWriter().write(csv, table);
        new TextReportWriter().write(txt, table);

        if (!Files.exists(csv) || !Files.exists(txt)) {
            throw new AssertionError(name + ": export file missing");
        }

        String textContent =
                Files.readString(txt, StandardCharsets.UTF_8);

        if (!textContent.equals(table.toText())) {
            throw new AssertionError(name + ": TXT content mismatch");
        }

        String csvContent =
                Files.readString(csv, StandardCharsets.UTF_8);

        String expectedCsv = buildExpectedCsv(table);

        if (!csvContent.equals(expectedCsv)) {
            throw new AssertionError(name + ": CSV content mismatch");
        }

        System.out.println(
                "PASS: " + name + " CSV and TXT contents verified");
    }

    private static String buildExpectedCsv(ReportTable table) {

        StringBuilder expected = new StringBuilder();

        appendCsvRow(expected, table.getHeadings());

        for (String[] row : table.getRows()) {
            appendCsvRow(expected, row);
        }

        return expected.toString();
    }

    private static void appendCsvRow(
            StringBuilder output, String[] cells) {

        for (int i = 0; i < cells.length; i++) {

            if (i > 0) {
                output.append(',');
            }

            output.append(CsvReportWriter.escape(cells[i]));
        }

        output.append("\r\n");
    }
}
