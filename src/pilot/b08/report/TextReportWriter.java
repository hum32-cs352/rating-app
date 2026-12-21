
package pilot.b08.report;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public final class TextReportWriter implements ReportWriter {

    public TextReportWriter() {
    }

    @Override
    public void write(Path destination, ReportTable report)
            throws IOException {

        if (destination == null || report == null) {
            throw new IllegalArgumentException(
                    "Destination and report are required");
        }

        String[] headings = report.getHeadings();
        String[][] rows = report.getRows();

        StringBuilder output = new StringBuilder();

        appendLine(output, headings);

        for (String[] row : rows) {
            appendLine(output, row);
        }

        Files.writeString(
                destination,
                output.toString(),
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE
        );
    }

    private static void appendLine(
            StringBuilder output, String[] cells) {

        for (int i = 0; i < cells.length; i++) {

            if (i > 0) {
                output.append(" | ");
            }

            output.append(escape(cells[i]));
        }

        output.append(System.lineSeparator());
    }

    static String escape(String value) {

        if (value == null) {
            return "\u2014";
        }

        return value
                .replace("\\", "\\\\")
                .replace("|", "\\|")
                .replace("\t", "\\t")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }
}
