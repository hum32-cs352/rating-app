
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

        Files.writeString(
                destination,
                report.toText(),
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE
        );
    }
}
