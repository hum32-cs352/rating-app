package pilot.b08.report;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class TextReportWriter implements ReportWriter {

    public TextReportWriter() {
    }

    @Override
    public void write(Path destination, ReportTable report)
            throws IOException {

        Files.writeString(destination, report.toText());
    }
}
    

