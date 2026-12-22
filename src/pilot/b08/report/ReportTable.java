
package pilot.b08.report;

public final class ReportTable {

    private final String[] headings;
    private final String[][] rows;

    public ReportTable(String[] headings, String[][] rows) {

        if (headings == null || rows == null) {
            throw new IllegalArgumentException(
                    "Headings and rows cannot be null");
        }

        if (headings.length == 0) {
            throw new IllegalArgumentException(
                    "Headings cannot be empty");
        }

        for (String heading : headings) {
            if (heading == null || heading.isBlank()) {
                throw new IllegalArgumentException(
                        "Headings cannot be null or blank");
            }
        }

        for (String[] row : rows) {
            if (row == null || row.length != headings.length) {
                throw new IllegalArgumentException(
                        "Every row must match the number of headings");
            }
        }

        this.headings = copyHeadings(headings);
        this.rows = copyRows(rows);
    }

    public String[] getHeadings() {
        return copyHeadings(headings);
    }

    public String[][] getRows() {
        return copyRows(rows);
    }

    /**
     * Returns the table as aligned text. Cells are escaped so a value can
     * never change the table layout: backslash, vertical bar, tab, carriage
     * return and line feed are written as \\, \|, \t, \r and \n.
     * A null cell is shown as an em dash. Every line ends with a line
     * separator, so callers must use print(), not println().
     */
    public String toText() {

        int columns = headings.length;
        String[] safeHeadings = new String[columns];
        String[][] safeRows = new String[rows.length][columns];
        int[] widths = new int[columns];

        for (int c = 0; c < columns; c++) {
            safeHeadings[c] = escape(headings[c]);
            widths[c] = safeHeadings[c].length();
        }

        for (int r = 0; r < rows.length; r++) {
            for (int c = 0; c < columns; c++) {
                safeRows[r][c] = escape(rows[r][c]);
                widths[c] = Math.max(widths[c], safeRows[r][c].length());
            }
        }

        StringBuilder sb = new StringBuilder();
        appendLine(sb, safeHeadings, widths);

        for (String[] row : safeRows) {
            appendLine(sb, row, widths);
        }

        return sb.toString();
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

    private static void appendLine(
            StringBuilder sb, String[] cells, int[] widths) {

        for (int c = 0; c < cells.length; c++) {

            if (c > 0) {
                sb.append(" | ");
            }

            sb.append(cells[c]);

            // Pad every column except the last, so lines have no trailing spaces.
            if (c < cells.length - 1) {
                for (int i = cells[c].length(); i < widths[c]; i++) {
                    sb.append(' ');
                }
            }
        }

        sb.append(System.lineSeparator());
    }

    private static String[] copyHeadings(String[] source) {
        return source.clone();
    }

    private static String[][] copyRows(String[][] source) {

        String[][] copy = new String[source.length][];

        for (int i = 0; i < source.length; i++) {
            copy[i] = source[i].clone();
        }

        return copy;
    }
}
