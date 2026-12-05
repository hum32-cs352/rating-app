package pilot.b08.report;

public final class ReportTable {

    private String[] headings;
    private String[][] rows;

    public ReportTable(String[] headings, String[][] rows) {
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
                sb.append(row[i]);
            }
            sb.append(System.lineSeparator());
        }

        return sb.toString();
    }

    private static String[] copyHeadings(String[] source) {
        if (source == null) {
            return null;
        }

        return source.clone();
    }

    private static String[][] copyRows(String[][] source) {
        if (source == null) {
            return null;
        }

        String[][] copy = new String[source.length][];

        for (int i = 0; i < source.length; i++) {
            if (source[i] != null) {
                copy[i] = source[i].clone();
            }
        }

        return copy;
    }
}
    

