package pilot.b08.report;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ReportWriterTest {

    public static void main(String[] args) throws Exception {

        Path folder = Files.createTempDirectory("b08-writer-test");

        testCsvNullCell(folder);
        testTxtNullCell(folder);
        testCsvSpecialCharacters(folder);
        testOverwriteProtection(folder);
        testNullArguments();
        testIoFailure(folder);
        testNoneValue(folder);

        System.out.println("ALL ReportWriter tests PASSED");
    }

    private static void testCsvNullCell(Path folder) throws Exception {
        ReportTable table = sampleTable();

        Path file = folder.resolve("null-cell.csv");
        new CsvReportWriter().write(file, table);

        String content = Files.readString(file);

        check(content.contains("Ali,"),
                "CSV null cell should be empty");
    }

    private static void testTxtNullCell(Path folder) throws Exception {
        ReportTable table = sampleTable();

        Path file = folder.resolve("null-cell.txt");
        new TextReportWriter().write(file, table);

        String content = Files.readString(file);

        check(content.contains("Ali | —"),
                "TXT null cell should display em dash");
    }

    private static void testCsvSpecialCharacters(Path folder)
            throws Exception {

        ReportTable table = new ReportTable(
                new String[]{"Name"},
                new String[][]{
                    {"Ali, Ahmed"},
                    {"He said \"Hello\""},
                    {"First line\nSecond line"}
                }
        );

        Path file = folder.resolve("special.csv");
        new CsvReportWriter().write(file, table);

        String content = Files.readString(file);

        check(content.contains("\"Ali, Ahmed\""),
                "CSV comma quoting");

        check(content.contains("\"He said \"\"Hello\"\"\""),
                "CSV double quote escaping");

        check(content.contains("\"First line\nSecond line\""),
                "CSV line break quoting");
    }

    private static void testOverwriteProtection(Path folder)
            throws Exception {

        Path csv = folder.resolve("existing.csv");
        Path txt = folder.resolve("existing.txt");

        Files.writeString(csv, "Original CSV");
        Files.writeString(txt, "Original TXT");

        expectIOException(() ->
                new CsvReportWriter().write(csv, sampleTable()));

        expectIOException(() ->
                new TextReportWriter().write(txt, sampleTable()));

        check(Files.readString(csv).equals("Original CSV"),
                "CSV overwrite protection");

        check(Files.readString(txt).equals("Original TXT"),
                "TXT overwrite protection");
    }

    private static void testNullArguments() throws Exception {

        expectIOException(() ->
                new CsvReportWriter().write(null, sampleTable()));

        expectIOException(() ->
                new CsvReportWriter().write(
                        Path.of("unused.csv"), null));

        expectIOException(() ->
                new TextReportWriter().write(null, sampleTable()));

        expectIOException(() ->
                new TextReportWriter().write(
                        Path.of("unused.txt"), null));
    }

    private static void testIoFailure(Path folder) throws Exception {

        Path directory = folder.resolve("directory");
        Files.createDirectory(directory);

        expectIOException(() ->
                new CsvReportWriter().write(directory, sampleTable()));

        expectIOException(() ->
                new TextReportWriter().write(directory, sampleTable()));

        System.out.println("PASS: Writer I/O failure propagation");
    }

    private static void testNoneValue(Path folder) throws Exception {
    ReportTable table = new ReportTable(
            new String[]{"Name", "Remarks"},
            new String[][]{{"Ali", "None"}}
    );

    Path csv = folder.resolve("none.csv");
    Path txt = folder.resolve("none.txt");

    new CsvReportWriter().write(csv, table);
    new TextReportWriter().write(txt, table);

    check(Files.readString(csv).contains("Ali,None"),
            "CSV should preserve None");

    check(Files.readString(txt).contains("Ali | None"),
            "TXT should preserve None");
}

    private static ReportTable sampleTable() {
        return new ReportTable(
                new String[]{"Name", "Marks"},
                new String[][]{{"Ali", null}}
        );
    }

    private static void expectIOException(IoAction action)
            throws Exception {

        try {
            action.run();
            throw new AssertionError("Expected IOException");
        } catch (IOException expected) {
            // Expected
        }
    }

    private static void check(boolean condition, String testName) {
        if (!condition) {
            throw new AssertionError("FAILED: " + testName);
        }

        System.out.println("PASS: " + testName);
    }

    @FunctionalInterface
    private interface IoAction {
        void run() throws Exception;
    }
}
