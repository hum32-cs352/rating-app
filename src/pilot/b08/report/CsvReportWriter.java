
package pilot.b08.report;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public final class CsvReportWriter implements ReportWriter {

    public CsvReportWriter() {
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

        try (BufferedWriter out = Files.newBufferedWriter(
                destination,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE)) {

            writeLine(out, headings);

            for (String[] row : rows) {
                writeLine(out, row);
            }
        }
    }

    private static void writeLine(
            BufferedWriter out, String[] cells)
            throws IOException {

        StringBuilder line = new StringBuilder();

        for (int i = 0; i < cells.length; i++) {

            if (i > 0) {
                line.append(',');
            }

            line.append(escape(cells[i]));
        }

        line.append("\r\n");
        out.write(line.toString());
    }

    static String escape(String value) {

        if (value == null) {
            return "";
        }

        boolean needsQuotes =
                value.indexOf(',') >= 0
                || value.indexOf('"') >= 0
                || value.indexOf('\t') >= 0
                || value.indexOf('\n') >= 0
                || value.indexOf('\r') >= 0;

        if (!needsQuotes) {
            return value;
        }

        return '"' + value.replace("\"", "\"\"") + '"';
    }
}
