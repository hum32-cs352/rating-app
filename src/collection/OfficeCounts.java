package collection;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

/**
 * Counts unique student seats from Dr. Humera Tariq's three original .xls rosters.
 * Prints counts only; creates no workbook.
 */
public class OfficeCounts {

    private static final int START_ROW_INDEX = 7; // Row 8 (0-based)
    private static final int COL_SEAT = 2;        // Column C
    private static final int COL_NAME = 3;        // Column D

    private static final int EXPECTED_Y2A = 75;
    private static final int EXPECTED_Y3B = 92;
    private static final int EXPECTED_Y4A = 80;

    public static void main(String[] args) {
        if (args.length < 1 || args[0].isBlank()) {
            System.out.println("BLOCKED: missing roster folder path.");
            System.exit(1);
        }

        File folder = new File(args[0]);
        if (!folder.isDirectory()) {
            System.out.println("BLOCKED: folder not found -> " + folder.getPath());
            System.exit(1);
        }

        String[] labels = {"Year 2 A", "Year 3 B", "Year 4 A"};
        String[] files  = {
            "BSCS (Morning) 2nd Year Section-A 2026(1).xls",
            "BSCS (Morning) 3rd Year Section-B 2026(1).xls",
            "BSCS (Morning) 4th Year Section-A 2026(1).xls"
        };
        String[] sheets = {"BSCS ", "BSCS", "BSCS"}; // Only Year 2 A has a trailing space
        int[] expected  = {EXPECTED_Y2A, EXPECTED_Y3B, EXPECTED_Y4A};

        boolean failed = false;
        for (int i = 0; i < labels.length; i++) {
            File roster = new File(folder, files[i]);
            if (!roster.isFile()) {
                System.out.println("BLOCKED");
                failed = true;
                continue;
            }
            try {
                int count = countUniqueSeats(roster, sheets[i]);
                System.out.println(labels[i] + " = " + count);
                if (count != expected[i]) {
                    System.out.println("FAIL");
                    failed = true;
                }
            } catch (IOException | IllegalArgumentException ex) {
                System.out.println("FAIL");
                failed = true;
            }
        }

        if (failed) {
            System.exit(1);
        }
    }

    private static int countUniqueSeats(File file, String sheetName) throws IOException {
        DataFormatter formatter = new DataFormatter();
        Set<String> seats = new HashSet<>();

        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = WorkbookFactory.create(fis)) {
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new IllegalArgumentException("Missing sheet");
            }

            for (int r = START_ROW_INDEX; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    continue;
                }
                Cell seatCell = row.getCell(COL_SEAT);
                Cell nameCell = row.getCell(COL_NAME);
                String seat = seatCell == null ? "" : formatter.formatCellValue(seatCell).trim();
                String name = nameCell == null ? "" : formatter.formatCellValue(nameCell).trim();

                if (seat.isEmpty() && name.isEmpty()) {
                    continue;
                }
                if (seat.isEmpty() || name.isEmpty()) {
                    continue;
                }
                seats.add(seat);
            }
        }
        return seats.size();
    }
}