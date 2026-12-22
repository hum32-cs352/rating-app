
package pilot.b08.report;

public final class ReportTableTest {

    private static final int EXPECTED = 18;
    private static int passed = 0;

    public static void main(String[] args) {

        testValidTable();
        testNullHeadings();
        testNullRows();
        testEmptyHeadings();
        testBlankHeading();
        testUnevenRows();
        testNullRow();
        testDefensiveCopies();
        testNullCellText();
        testNullCellPreserved();
        testToTextEscaping();
        testToTextAlignment();
        testToTextEndsWithOneLineSeparator();

        if (passed != EXPECTED) {
            throw new AssertionError(
                    "Expected " + EXPECTED + " checks but ran " + passed);
        }

        System.out.println("\nPassed: " + passed + "/" + EXPECTED);
        System.out.println("ALL ReportTable tests PASSED");
    }

    private static void testValidTable() {

        ReportTable table = new ReportTable(
                new String[]{"Name", "Marks"},
                new String[][]{{"Ali", "90"}}
        );

        check(table.getHeadings().length == 2,
                "Valid headings");

        check(table.getRows().length == 1,
                "Valid rows");
    }

    private static void testNullHeadings() {

        expectInvalid(() ->
                new ReportTable(null, new String[][]{{"Ali"}}));

        check(true, "Null headings rejected");
    }

    private static void testNullRows() {

        expectInvalid(() ->
                new ReportTable(new String[]{"Name"}, null));

        check(true, "Null rows rejected");
    }

    private static void testEmptyHeadings() {

        expectInvalid(() ->
                new ReportTable(
                        new String[]{},
                        new String[][]{}
                ));

        check(true, "Empty headings rejected");
    }

    private static void testBlankHeading() {

        expectInvalid(() ->
                new ReportTable(
                        new String[]{"   "},
                        new String[][]{{"Ali"}}
                ));

        check(true, "Blank heading rejected");

        expectInvalid(() ->
                new ReportTable(
                        new String[]{null},
                        new String[][]{{"Ali"}}
                ));

        check(true, "Null heading element rejected");
    }

    private static void testUnevenRows() {

        expectInvalid(() ->
                new ReportTable(
                        new String[]{"Name", "Marks"},
                        new String[][]{{"Ali"}}
                ));

        check(true, "Uneven rows rejected");
    }

    private static void testNullRow() {

        expectInvalid(() ->
                new ReportTable(
                        new String[]{"Name"},
                        new String[][]{null}
                ));

        check(true, "Null row rejected");
    }

    private static void testDefensiveCopies() {

        String[] headings = {"Name"};
        String[][] rows = {{"Ali"}};

        ReportTable table = new ReportTable(headings, rows);

        headings[0] = "Changed";
        rows[0][0] = "Changed";

        check(table.getHeadings()[0].equals("Name"),
                "Constructor headings copy");

        check(table.getRows()[0][0].equals("Ali"),
                "Constructor rows copy");

        String[] returnedHeadings = table.getHeadings();
        String[][] returnedRows = table.getRows();

        returnedHeadings[0] = "Changed";
        returnedRows[0][0] = "Changed";

        check(table.getHeadings()[0].equals("Name"),
                "Getter headings copy");

        check(table.getRows()[0][0].equals("Ali"),
                "Getter rows copy");
    }

    private static void testNullCellText() {

        ReportTable table = new ReportTable(
                new String[]{"Name", "Marks"},
                new String[][]{{"Ali", null}}
        );

        check(table.toText().contains("Ali  | \u2014"),
                "Null cell should display em dash");
    }

    private static void testToTextEscaping() {

        ReportTable table = new ReportTable(
                new String[]{"Name"},
                new String[][]{
                    {"a|b"}, {"x\ty"}, {"l1\nl2"}, {"c\rd"}, {"b\\s"}
                }
        );

        String nl = System.lineSeparator();
        String expected = "Name"  + nl
                + "a\\|b"       + nl
                + "x\\ty"       + nl
                + "l1\\nl2"     + nl
                + "c\\rd"       + nl
                + "b\\\\s"    + nl;

        check(table.toText().equals(expected),
                "toText escapes bar, tab, line breaks and backslash");
    }

    private static void testToTextAlignment() {

        ReportTable table = new ReportTable(
                new String[]{"Name", "Marks"},
                new String[][]{{"Ali", "90"}, {"Muhammad", null}}
        );

        String nl = System.lineSeparator();
        String expected = "Name     | Marks" + nl
                + "Ali      | 90"    + nl
                + "Muhammad | \u2014"   + nl;

        check(table.toText().equals(expected),
                "toText aligns columns and shows em dash for null");
    }

    private static void testToTextEndsWithOneLineSeparator() {

        ReportTable table = new ReportTable(
                new String[]{"Name"},
                new String[][]{{"Ali"}}
        );

        String nl = System.lineSeparator();

        check(table.toText().endsWith("Ali" + nl)
                        && !table.toText().endsWith(nl + nl),
                "toText ends with exactly one line separator");
    }

    private static void testNullCellPreserved() {

        ReportTable table = new ReportTable(
                new String[]{"Name", "Marks"},
                new String[][]{{"Ali", null}}
        );

        check(table.getRows()[0][1] == null,
                "Null data cell should be preserved");
    }

    private static void expectInvalid(Runnable action) {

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
}
