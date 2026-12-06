package collection;

import domain.Section;
import domain.Student;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import org.apache.poi.ss.usermodel.*;

public class AttendanceReader {

    public AttendanceReader() {
    }

    public Register read(File file, String sheetName, Section section) throws IOException {
        // Check wrong input
        if (file == null || sheetName == null || sheetName.isBlank() || section == null) {
            throw new IllegalArgumentException("File, sheetName and section are required");
        }

        Register result = new Register();
        DataFormatter formatter = new DataFormatter();

        try (InputStream in = new FileInputStream(file);
             Workbook workbook = WorkbookFactory.create(in)) {

            // Do not trim sheet name - "BSCS " has a space
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new IllegalArgumentException("Sheet not found: " + sheetName);
            }

            // Row 8 in Excel = index 7 in Java
            for (int r = 7; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                String seat = getText(formatter, row.getCell(2)); // Column C
                String name = getText(formatter, row.getCell(3)); // Column D

                if (seat.isEmpty() && name.isEmpty()) continue; // empty row -> skip

                if (seat.isEmpty() || name.isEmpty()) {
                    throw new IllegalArgumentException("Row " + (r + 1) + ": Seat and Name required");
                }

                if (!seat.equals(seat.strip())) {
                    throw new IllegalArgumentException("Row " + (r + 1) + ": Seat has extra space");
                }

                Student old = result.findBySeatNo(seat);
                if (old == null) {
                    result.add(new Student(seat, name, section));
                } else if (!old.getName().equals(name)) {
                    throw new IllegalArgumentException("Row " + (r + 1) + ": Same seat, different name");
                }
                // else same seat + same name -> skip duplicate
            }

            if (result.getAll().length == 0) {
                throw new IllegalArgumentException("No students found in sheet: " + sheetName);
            }

            return result;
        }
    }

    private String getText(DataFormatter f, Cell c) {
        if (c == null) return "";
        return f.formatCellValue(c);
    }
}