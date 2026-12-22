package collection;

import domain.Section;
import domain.Student;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class AttendanceReaderDemo {

    public static void main(String[] args) throws Exception {
        testImport();
        System.out.println("All tests passed!");
        runFullDemo();
    }

    // Test 5 cases: valid / duplicate / bad / empty / wrong sheet
    public static void testImport() throws Exception {
        AttendanceReader reader = new AttendanceReader();
        Section secA = new Section("A");

        // 1. Valid
        File valid = makeFile("valid.xls", "BSCS", new String[][]{{"B22-001", "Ali"}, {"B22-002", "Sara"}});
        if (reader.read(valid, "BSCS", secA).getAll().length != 2) {
            throw new RuntimeException("Valid test failed");
        }
        System.out.println("PASS: valid");

        // 2. Duplicate (same seat + same name) -> skip, count = 1
        File dup = makeFile("dup.xls", "BSCS", new String[][]{{"B22-001", "Ali"}, {"B22-001", "Ali"}});
        if (reader.read(dup, "BSCS", secA).getAll().length != 1) {
            throw new RuntimeException("Duplicate test failed");
        }
        System.out.println("PASS: duplicate skipped");

        // 3. Bad (same seat + different name) -> error
        File bad = makeFile("bad.xls", "BSCS", new String[][]{{"B22-001", "Ali"}, {"B22-001", "Sara"}});
        try {
            reader.read(bad, "BSCS", secA);
            throw new RuntimeException("Bad test failed");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS: bad rejected");
        }

        // 4. Empty -> error
        File empty = makeFile("empty.xls", "BSCS", new String[][]{});
        try {
            reader.read(empty, "BSCS", secA);
            throw new RuntimeException("Empty test failed");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS: empty rejected");
        }

        // 5. Wrong sheet -> error
        try {
            reader.read(valid, "WRONG", secA);
            throw new RuntimeException("Wrong sheet test failed");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS: wrong sheet rejected");
        }
    }

    // Helper: make a small .xls file, data starts at Row 8
    private static File makeFile(String fileName, String sheetName, String[][] students) throws IOException {
        Workbook wb = new HSSFWorkbook();
        Sheet sheet = wb.createSheet(sheetName);
        for (int i = 0; i < students.length; i++) {
            Row row = sheet.createRow(7 + i);
            row.createCell(2).setCellValue(students[i][0]); // C = Seat
            row.createCell(3).setCellValue(students[i][1]); // D = Name
        }
        File f = new File(fileName);
        try (FileOutputStream out = new FileOutputStream(f)) {
            wb.write(out);
        }
        wb.close();
        return f;
    }

    // Make fake attendance: 15 lectures, random 0/1
    public static List<AttendanceRecord> populateDemo(Register reg, Course course, Section section) {
        List<AttendanceRecord> list = new ArrayList<>();
        Random random = new Random(352);

        for (Student s : reg.getAll()) {
            AttendanceRecord rec = new AttendanceRecord(s, course, section, 15);
            for (int lec = 1; lec <= 15; lec++) {
                rec.mark(lec, random.nextInt(2));
            }
            list.add(rec);
        }

        // Sort by seat - simple bubble sort, beginner friendly
        for (int i = 0; i < list.size(); i++) {
            for (int j = i + 1; j < list.size(); j++) {
                if (list.get(j).getStudent().getSeatNo().compareTo(list.get(i).getStudent().getSeatNo()) < 0) {
                    AttendanceRecord temp = list.get(i);
                    list.set(i, list.get(j));
                    list.set(j, temp);
                }
            }
        }
        return list;
    }

    public static void testAttendance(Register reg, Course course, Section section) {
        List<AttendanceRecord> records = new ArrayList<>();
        Student[] students = reg.getAll();
        for (int i = 0; i < students.length; i++) {
            AttendanceRecord record;
            if (i == 0) {
                record = new AttendanceRecord(students[i], course, section, 15);
                for (int j = 1; j <= 15; j++) {
                    record.mark(j, j <= 9 ? 1 : 0);
                }
            } else if (i == 1) {
                record = new AttendanceRecord(students[i], course, section, 4);
                record.mark(1, 1);
                record.mark(2, 1);
                record.mark(3, 1);
                record.mark(4, 0);
            } else if (i == 2) {
                record = new AttendanceRecord(students[i], course, section, 4);
                record.mark(1, 1);
                record.mark(2, 1);
                record.mark(3, 0);
            } else {
                record = new AttendanceRecord(students[i], course, section, 4);
                record.mark(1, 1);
                record.mark(2, 1);
                record.mark(3, 1);
                record.mark(4, 0);
            }
            records.add(record);
        }

        if (records.size() < 4) {
            System.out.println("At least 4 students are required for testing");
            return;
        }
        for (int i = 0; i < 4; i++) {
            System.out.println("test " + (i + 1) + " :" + records.get(i).getPercentage());
            System.out.println("status :" + records.get(i).getStatus());
        }
        System.out.println("Attendance tests completed");
    }

    // Make ONE .xlsx with 3 sheets: Y2_A, Y3_B, Y4_A
    public static void writeReport(Path outPath, Map<String, List<AttendanceRecord>> data) throws IOException {
        Workbook wb = new XSSFWorkbook();

        String[] sheets = {"Y2_A", "Y3_B", "Y4_A"};
        for (String key : sheets) {
            Sheet sheet = wb.createSheet(key);
            List<AttendanceRecord> records = data.get(key);
            if (records == null) records = new ArrayList<>();

            // Row 0: Label
            sheet.createRow(0).createCell(0).setCellValue("SYNTHETIC ATTENDANCE — TEST DATA ONLY");

            // Row 1: Header
            Row header = sheet.createRow(1);
            header.createCell(0).setCellValue("Seat");
            header.createCell(1).setCellValue("Name");
            for (int i = 1; i <= 15; i++) {
                header.createCell(1 + i).setCellValue("Lecture " + i);
            }
            header.createCell(17).setCellValue("Total");
            header.createCell(18).setCellValue("%");
            header.createCell(19).setCellValue("Status");

            // Rows 2+: Data
            int rowNum = 2;
            for (AttendanceRecord rec : records) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(rec.getStudent().getSeatNo());
                row.createCell(1).setCellValue(rec.getStudent().getName());
                for (int lec = 1; lec <= 15; lec++) {
                    if (rec.getMark(lec) != null) {
                        row.createCell(1 + lec).setCellValue(rec.getMark(lec));
                    }
                }
                row.createCell(17).setCellValue(rec.getTotal());
                if (rec.getPercentage() != null) {
                    row.createCell(18).setCellValue(rec.getPercentage());
                }
                row.createCell(19).setCellValue(rec.getStatus().toString());
            }
        }

        try (FileOutputStream out = new FileOutputStream(outPath.toFile())) {
            wb.write(out);
        }
        wb.close();
        System.out.println("Report made: " + outPath);
    }

    // Full demo: read 3 real files -> make report
    public static void runFullDemo() throws Exception {
        AttendanceReader reader = new AttendanceReader();
        Section secA = new Section("A");
        Section secB = new Section("B");
        Course course = new Course("CS-352", "Course Title", "documents/CS-352_outline.docx");

        Register y2 = reader.read(new File("BSCS (Morning) 2nd Year Section-A 2026(1).xls"), "BSCS ", secA);
        Register y3 = reader.read(new File("BSCS (Morning) 3rd Year Section-B 2026(1).xls"), "BSCS", secB);
        Register y4 = reader.read(new File("BSCS (Morning) 4th Year Section-A 2026(1).xls"), "BSCS", secA);

        System.out.println("Counts: " + y2.getAll().length + " / " + y3.getAll().length + " / " + y4.getAll().length);

        Map<String, List<AttendanceRecord>> map = new HashMap<>();
        map.put("Y2_A", populateDemo(y2, course, secA));
        map.put("Y3_B", populateDemo(y3, course, secB));
        map.put("Y4_A", populateDemo(y4, course, secA));

        writeReport(Path.of("demo_attendance.xlsx"), map);
    }
}