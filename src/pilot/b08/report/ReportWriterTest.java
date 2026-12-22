
package pilot.b08.report;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ReportWriterTest {

    private static final int EXPECTED = 24;
    private static int passed = 0;

    public static void main(String[] args) throws Exception {

        Path folder = Files.createTempDirectory("b08-writer-test");

        testCsvNullCell(folder);
        testTxtNullCell(folder);
        testCsvSpecialCharacters(folder);
        testTxtSpecialCharacters(folder);
        testOverwriteProtection(folder);
        testNullArguments();
        testIoFailure(folder);
        testNoneValue(folder);
        testTxtEqualsToText(folder);

        if (passed != EXPECTED) {
            throw new AssertionError(
                    "Expected " + EXPECTED + " checks but ran " + passed);
        }

        System.out.println("\nPassed: " + passed + "/" + EXPECTED);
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

        check(content.contains("Ali  | \u2014"),
                "TXT null cell should display em dash");
    }

    private static void testCsvSpecialCharacters(Path folder)
            throws Exception {

        ReportTable table = new ReportTable(
                new String[]{"Name"},
                new String[][]{
                    {"Ali, Ahmed"},
                    {"He said \"Hello\""},
                    {"First line\nSecond line"},
                    {"Ali\tAhmed"}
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

        check(content.contains("\"Ali\tAhmed\""),
                "CSV tab quoting");
    }

    private static void testTxtSpecialCharacters(Path folder)
            throws Exception {

        ReportTable table = new ReportTable(
                new String[]{"Name"},
                new String[][]{
                    {"Ali|Ahmed"},
                    {"Ali\tAhmed"},
                    {"First line\nSecond line"},
                    {"Ali\rAhmed"},
                    {"Ali\\Ahmed"}
                }
        );

        Path file = folder.resolve("special.txt");

        new TextReportWriter().write(file, table);

        String content = Files.readString(file);

        check(content.contains("Ali\\|Ahmed"),
                "TXT separator escaping");

        check(content.contains("Ali\\tAhmed"),
                "TXT tab escaping");

        check(content.contains("First line\\nSecond line"),
                "TXT newline escaping");

        check(content.contains("Ali\\rAhmed"),
                "TXT carriage return escaping");

        check(content.contains("Ali\\\\Ahmed"),
                "TXT backslash escaping");
    }

    private static void testOverwriteProtection(Path folder)
            throws Exception {

        Path csv = folder.resolve("existing.csv");
        Path txt = folder.resolve("existing.txt");

        Files.writeString(csv, "Original CSV");
        Files.writeString(txt, "Original TXT");

        expectIOException(() ->
                new CsvReportWriter().write(csv, sampleTable()));
        check(true, "CSV overwrite protection");

        expectIOException(() ->
                new TextReportWriter().write(txt, sampleTable()));
        check(true, "TXT overwrite protection");

        check(Files.readString(csv).equals("Original CSV"),
                "CSV existing content preserved");

        check(Files.readString(txt).equals("Original TXT"),
                "TXT existing content preserved");
    }

    private static void testNullArguments() throws Exception {

        expectIllegalArgument(() ->
                new CsvReportWriter().write(null, sampleTable()));
        check(true, "CSV null destination");

        expectIllegalArgument(() ->
                new CsvReportWriter().write(Path.of("unused.csv"), null));
        check(true, "CSV null report");

        expectIllegalArgument(() ->
                new TextReportWriter().write(null, sampleTable()));
        check(true, "TXT null destination");

        expectIllegalArgument(() ->
                new TextReportWriter().write(Path.of("unused.txt"), null));
        check(true, "TXT null report");
    }

    private static void testIoFailure(Path folder) throws Exception {

        Path directory = folder.resolve("directory");
        Files.createDirectory(directory);

        expectIOException(() ->
                new CsvReportWriter().write(directory, sampleTable()));
        check(true, "CSV I/O failure propagation");

        expectIOException(() ->
                new TextReportWriter().write(directory, sampleTable()));
        check(true, "TXT I/O failure propagation");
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

        check(Files.readString(txt).contains("Ali  | None"),
                "TXT should preserve None");
    }

    private static void testTxtEqualsToText(Path folder) throws Exception {

        ReportTable table = new ReportTable(
                new String[]{"Name", "Note"},
                new String[][]{{"Ali|Ahmed", "a\tb"}, {"Sara", null}}
        );

        Path txt = folder.resolve("equals-totext.txt");
        new TextReportWriter().write(txt, table);

        check(Files.readString(txt, java.nio.charset.StandardCharsets.UTF_8)
                        .equals(table.toText()),
                "TXT file is exactly toText()");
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
            // Expected result.
        }
    }

    private static void expectIllegalArgument(IoAction action)
            throws Exception {

        try {
            action.run();
            throw new AssertionError(
                    "Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // Expected result.
        }
    }

    private static void check(boolean condition, String testName) {

        if (!condition) {
            throw new AssertionError("FAILED: " + testName);
        }

        passed++;
        System.out.println("PASS: " + testName);
    }

    @FunctionalInterface
    private interface IoAction {
        void run() throws Exception;
    }
}
