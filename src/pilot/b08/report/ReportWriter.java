package pilot.b08.report;

import java.io.IOException;
import java.nio.file.Path;

public interface ReportWriter {
    void write(Path destination, ReportTable report) throws IOException;
}
