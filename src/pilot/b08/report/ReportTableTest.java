
package pilot.b08.report;

public final class ReportTableTest {

    public static void main(String[] args) {

        testValidTable();
        testNullHeadings();
        testNullRows();
        testUnevenRows();
        testNullRow();
        testDefensiveCopies();
        testNullCellText();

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
    }

    private static void testNullRows() {
        expectInvalid(() ->
                new ReportTable(new String[]{"Name"}, null));
    }

    private static void testUnevenRows() {
        expectInvalid(() ->
                new ReportTable(
                        new String[]{"Name", "Marks"},
                        new String[][]{{"Ali"}}
                ));
    }

    private static void testNullRow() {
        expectInvalid(() ->
                new ReportTable(
                        new String[]{"Name"},
                        new String[][]{null}
                ));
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

        check(table.toText().contains("Ali | —"),
                "Null cell should display em dash");
    }

    private static void expectInvalid(Runnable action) {
        try {
            action.run();
            throw new AssertionError(
                    "Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // Expected result
        }
    }

    private static void check(boolean condition, String testName) {
        if (!condition) {
            throw new AssertionError("FAILED: " + testName);
        }

        System.out.println("PASS: " + testName);
    }
}
