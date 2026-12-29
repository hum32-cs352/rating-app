package collection;

import domain.SectionName;
import domain.Student;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

/** Reads the students of one section from an office attendance workbook. */
public class AttendanceReader {

    public AttendanceReader() {
    }

    /**
     * Reads the seat numbers (column C) and names (column D), starting at
     * Excel row 8, from the named sheet. Every student gets the given section name.
     *
     * @throws IllegalArgumentException for a missing argument, an unknown sheet,
     *         an incomplete row, a seat with extra spaces, one seat with two
     *         different names, or a sheet with no students
     */
    public Register read(File file, String sheetName, SectionName sectionName) throws IOException {
        if (file == null || sheetName == null || sheetName.isBlank() || sectionName == null) {
            throw new IllegalArgumentException("File, sheetName and sectionName are required");
        }

        Register result = new Register();
        DataFormatter formatter = new DataFormatter();

        try (InputStream in = new FileInputStream(file);
             Workbook workbook = openWorkbook(in)) {

            // Do not trim the sheet name: one office sheet is called "BSCS " with a space.
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new IllegalArgumentException("Sheet not found: " + sheetName);
            }

            // Excel row 8 is index 7.
            for (int r = 7; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    continue;
                }

                String seat = getText(formatter, row.getCell(2)); // column C
                String name = getText(formatter, row.getCell(3)); // column D

                if (seat.isEmpty() && name.isEmpty()) {
                    continue;
                }
                if (seat.isEmpty() || name.isEmpty()) {
                    String missing = name.isEmpty() ? "name" : "seat number";
                    throw new IllegalArgumentException(
                    sheetName.strip() + ", row " + (r + 1) + ": missing " + missing);
                }
                if (!seat.equals(seat.strip())) {
                    throw new IllegalArgumentException("Row " + (r + 1) + ": seat has extra space");
                }

                Student existing = result.findBySeatNo(seat);
                if (existing == null) {
                    result.add(new Student(seat, name, sectionName));
                } else if (!existing.getName().equals(name)) {
                    throw new IllegalArgumentException("Row " + (r + 1) + ": same seat, different name");
                }
                // same seat and same name: a duplicate row, skip it
            }

            if (result.getAll().length == 0) {
                throw new IllegalArgumentException("No students found in sheet: " + sheetName);
            }
            return result;
        }
    }

    private Workbook openWorkbook(InputStream in) throws IOException {
        try {
        return WorkbookFactory.create(in);
        } 
        
        catch (RuntimeException e) {
        throw new IOException("Cannot read workbook: empty or corrupt file", e);
        }

    }

    private String getText(DataFormatter formatter, Cell cell) {
        if (cell == null) {
            return "";
        }
        return formatter.formatCellValue(cell);
    }
}
