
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

    public String toText() {

        StringBuilder sb = new StringBuilder();

        // Headings
        for (int i = 0; i < headings.length; i++) {

            if (i > 0) {
                sb.append(" | ");
            }

            sb.append(headings[i]);
        }

        sb.append(System.lineSeparator());

        // Rows
        for (String[] row : rows) {

            for (int i = 0; i < row.length; i++) {

                if (i > 0) {
                    sb.append(" | ");
                }

                sb.append(row[i] == null ? "\u2014" : row[i]);
            }

            sb.append(System.lineSeparator());
        }

        return sb.toString();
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
