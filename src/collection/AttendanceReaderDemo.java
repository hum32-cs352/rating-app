package collection;

import domain.Section;
import domain.SectionName;
import domain.Student;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Tests AttendanceReader and AttendanceRecord, then writes one synthetic
 * attendance workbook with three sheets. Only synthetic marks are written;
 * original office files stay outside the repo and are never exported.
 */
public class AttendanceReaderDemo {

    private static final String COURSE_CODE = "CS-352";
    private static final int SEMESTER = 2;
    private static final String[] SHEETS = {"Y2_A", "Y3_B", "Y4_A"};
    private static final DataFormatter FORMATTER = new DataFormatter();
    private static int checks = 0;

    public static void main(String[] args) throws Exception {
        testImport();
        testAttendance();
        runFullDemo();
        System.out.println();
        System.out.println("Checks passed: " + checks);
        System.out.println("ATTENDANCE READER DEMO PASSED");
    }

    // ---------------------------------------------------------------- import tests

    public static void testImport() throws Exception {
        AttendanceReader reader = new AttendanceReader();
        Path folder = Files.createTempDirectory("b03-attendance");

        try {
            File valid = makeFile(folder, "valid.xls", "BSCS",
                    new String[][]{{"B22-001", "Ali"}, {"B22-002", "Sara"}});
            Register register = reader.read(valid, "BSCS", SectionName.A);
            check(register.getAll().length == 2, "valid file gives two students");
            check(register.findBySeatNo("B22-001").getSectionName() == SectionName.A,
                    "students get the requested section");

            File dup = makeFile(folder, "dup.xls", "BSCS",
                    new String[][]{{"B22-001", "Ali"}, {"B22-001", "Ali"}});
            check(reader.read(dup, "BSCS", SectionName.A).getAll().length == 1,
                    "same seat and same name is skipped");

            File bad = makeFile(folder, "bad.xls", "BSCS",
                    new String[][]{{"B22-001", "Ali"}, {"B22-001", "Sara"}});
            expectRejected(() -> reader.read(bad, "BSCS", SectionName.A),
                    "same seat with a different name is rejected");

            File empty = makeFile(folder, "empty.xls", "BSCS", new String[][]{});
            expectRejected(() -> reader.read(empty, "BSCS", SectionName.A),
                    "a sheet with no students is rejected");

            expectRejected(() -> reader.read(valid, "WRONG", SectionName.A),
                    "an unknown sheet is rejected");

            File spaced = makeFile(folder, "spaced.xls", "BSCS ",
                    new String[][]{{"B22-001", "Ali"}});
            check(reader.read(spaced, "BSCS ", SectionName.B).getAll().length == 1,
                    "sheet name with a trailing space is found when asked for exactly");
            expectRejected(() -> reader.read(spaced, "BSCS", SectionName.B),
                    "the sheet name is not trimmed");

            File extraSpace = makeFile(folder, "seatspace.xls", "BSCS",
                    new String[][]{{"B22-001 ", "Ali"}});
            expectRejected(() -> reader.read(extraSpace, "BSCS", SectionName.A),
                    "a seat with extra space is rejected");

            expectRejected(() -> reader.read(null, "BSCS", SectionName.A), "null file rejected");
            expectRejected(() -> reader.read(valid, " ", SectionName.A), "blank sheet name rejected");
            expectRejected(() -> reader.read(valid, "BSCS", null), "null section name rejected");

            File noName = makeFile(folder, "noname.xls", "BSCS",
                    new String[][]{{"TEST-01", ""}});
            String message = "";
            try {
                reader.read(noName, "BSCS", SectionName.A);
            } catch (IllegalArgumentException e) {
                message = e.getMessage();
            }
            check("BSCS, row 8: missing name".equals(message), "missing name is reported");

            File zero = Files.createFile(folder.resolve("zero.xls")).toFile();
            File corrupt = Files.writeString(folder.resolve("corrupt.xls"), "not an excel file").toFile();
            for (File broken : new File[]{zero, corrupt}) {
                boolean rejected = false;
                try {
                    reader.read(broken, "BSCS", SectionName.A);
                } catch (IOException e) {
                    rejected = true;
                }
                check(rejected, broken.getName() + " gives IOException");
            }
        } finally {
            deleteFolder(folder);
        }
    }

    // ------------------------------------------------------------ attendance tests

    public static void testAttendance() throws Exception {
        Course course = new Course(COURSE_CODE, "Object Oriented Programming", "outline.pdf");
        Section section = new Section(COURSE_CODE, 2, SEMESTER, SectionName.A);

        Student[] students = {
            new Student("S-001", "Ali Raza", SectionName.A),
            new Student("S-002", "Sara Noor", SectionName.A),
            new Student("S-003", "Umar Farooq", SectionName.A),
            new Student("S-004", "Hina Raza", SectionName.A)
        };

        // 9 of 15 present = 60%: form and fee.
        AttendanceRecord sixty = new AttendanceRecord(students[0], course, section, 15);
        for (int lecture = 1; lecture <= 15; lecture++) {
            sixty.mark(lecture, lecture <= 9 ? 1 : 0);
        }
        check(sixty.getPercentage() == 60.0, "9 of 15 is 60%");
        check(sixty.getStatus() == AttendanceRecord.Status.FORM_AND_FEE_REQUIRED,
                "60% needs form and fee");

        // 3 of 4 present = 75%: eligible.
        AttendanceRecord seventyFive = new AttendanceRecord(students[1], course, section, 4);
        seventyFive.mark(1, 1);
        seventyFive.mark(2, 1);
        seventyFive.mark(3, 1);
        seventyFive.mark(4, 0);
        check(seventyFive.getPercentage() == 75.0, "3 of 4 is 75%");
        check(seventyFive.getStatus() == AttendanceRecord.Status.ELIGIBLE,
                "75% is eligible");

        // One lecture not marked yet: incomplete.
        AttendanceRecord missing = new AttendanceRecord(students[2], course, section, 4);
        missing.mark(1, 1);
        missing.mark(2, 1);
        missing.mark(3, 0);
        check(missing.getPercentage() == null, "a missing mark gives no percentage");
        check(missing.getStatus() == AttendanceRecord.Status.INCOMPLETE,
                "a missing mark is INCOMPLETE");

        // Correction: the last mark is entered and the status becomes known.
        missing.mark(4, 1);
        check(missing.getPercentage() == 75.0, "after the correction 3 of 4 is 75%");
        check(missing.getStatus() == AttendanceRecord.Status.ELIGIBLE,
                "correction makes the student eligible");

        // A mark can also be changed after it was set.
        AttendanceRecord corrected = new AttendanceRecord(students[3], course, section, 4);
        corrected.mark(1, 1);
        corrected.mark(2, 1);
        corrected.mark(3, 0);
        corrected.mark(4, 0);
        check(corrected.getStatus() == AttendanceRecord.Status.NOT_ELIGIBLE,
                "2 of 4 (50%) is not eligible");
        corrected.mark(3, 1);
        check(corrected.getTotal() == 3, "changing a mark changes the total");

        // Reject a Section A student in Section B.
        Section sectionB = new Section(COURSE_CODE, 2, SEMESTER, SectionName.B);
        expectRejected(
                () -> new AttendanceRecord(students[0], course, sectionB, 15),
                "Section A student is rejected in Section B"
        );

        // 20-lecture test: 14/20 = 70%, then change one absence to present.
        AttendanceRecord twenty = new AttendanceRecord(students[0], course, section, 20);
        for (int lecture = 1; lecture <= 20; lecture++) {
            twenty.mark(lecture, lecture <= 14 ? 1 : 0);
        }
        check(twenty.getTotal() == 14, "14 of 20 lectures are present");
        check(twenty.getPercentage() == 70.0, "14 of 20 is 70%");
        check(twenty.getStatus() == AttendanceRecord.Status.FORM_AND_FEE_REQUIRED,
                "70% requires form and fee");

        twenty.mark(15, 1);
        check(twenty.getTotal() == 15, "corrected attendance total is 15");
        check(twenty.getPercentage() == 75.0, "15 of 20 is 75%");
        check(twenty.getStatus() == AttendanceRecord.Status.ELIGIBLE,
                "75% is eligible after correction");
    }

    // ------------------------------------------------------------------ full demo

    /**
     * Uses synthetic registers only and writes one synthetic attendance workbook.
     * Original office roster names and data are never exported.
     */
    public static void runFullDemo() throws Exception {
        Course course = new Course(
                COURSE_CODE,
                "Object Oriented Programming",
                "documents/CS-352_outline.docx"
        );

        Section secY2A = new Section(COURSE_CODE, 2, SEMESTER, SectionName.A);
        Section secY3B = new Section(COURSE_CODE, 3, SEMESTER, SectionName.B);
        Section secY4A = new Section(COURSE_CODE, 4, SEMESTER, SectionName.A);

        Register y2 = syntheticRegister(75, SectionName.A);
        Register y3 = syntheticRegister(92, SectionName.B);
        Register y4 = syntheticRegister(80, SectionName.A);

        System.out.println("Using synthetic registers for demo only.");
        System.out.println("Counts: " + y2.getAll().length + " / "
                + y3.getAll().length + " / " + y4.getAll().length);

        Map<String, List<AttendanceRecord>> data = new LinkedHashMap<>();
        data.put("Y2_A", populateDemo(y2, course, secY2A));
        data.put("Y3_B", populateDemo(y3, course, secY3B));
        data.put("Y4_A", populateDemo(y4, course, secY4A));

        Path out = Path.of("out", "b03", "demo_attendance.xlsx");
        Files.createDirectories(out.getParent());
        writeReport(out, data);
        checkReport(out, data);
    }

    private static Register syntheticRegister(int count, SectionName sectionName) {
        Register register = new Register();
        for (int i = 1; i <= count; i++) {
            register.add(new Student(String.format("S-%03d", i),
                    "Student " + i, sectionName));
        }
        return register;
    }

    /** Synthetic attendance: 15 lectures, random 0 or 1, same seed every run. */
    public static List<AttendanceRecord> populateDemo(Register register, Course course, Section section) {
        List<AttendanceRecord> list = new ArrayList<>();
        Random random = new Random(352);

        for (Student student : register.getAll()) {
            AttendanceRecord record = new AttendanceRecord(student, course, section, 15);
            for (int lecture = 1; lecture <= 15; lecture++) {
                record.mark(lecture, random.nextInt(2));
            }
            list.add(record);
        }

        list.sort(Comparator.comparing((AttendanceRecord r) -> r.getStudent().getSeatNo()));
        return list;
    }

    /** One .xlsx with three sheets: Y2_A, Y3_B and Y4_A. */
    public static void writeReport(Path outPath, Map<String, List<AttendanceRecord>> data) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            for (String key : SHEETS) {
                Sheet sheet = workbook.createSheet(key);
                List<AttendanceRecord> records = data.get(key);
                if (records == null) {
                    records = new ArrayList<>();
                }

                sheet.createRow(0).createCell(0).setCellValue("SYNTHETIC ATTENDANCE - TEST DATA ONLY");

                Row header = sheet.createRow(1);
                header.createCell(0).setCellValue("Seat");
                header.createCell(1).setCellValue("Name");
                for (int i = 1; i <= 15; i++) {
                    header.createCell(1 + i).setCellValue("Lecture " + i);
                }
                header.createCell(17).setCellValue("Total");
                header.createCell(18).setCellValue("%");
                header.createCell(19).setCellValue("Status");

                int rowNumber = 2;
                for (AttendanceRecord record : records) {
                    Row row = sheet.createRow(rowNumber++);
                    row.createCell(0).setCellValue(record.getStudent().getSeatNo());
                    row.createCell(1).setCellValue(record.getStudent().getName());
                    for (int lecture = 1; lecture <= 15; lecture++) {
                        if (record.getMark(lecture) != null) {
                            row.createCell(1 + lecture).setCellValue(record.getMark(lecture));
                        }
                    }
                    row.createCell(17).setCellValue(record.getTotal());
                    if (record.getPercentage() != null) {
                        row.createCell(18).setCellValue(record.getPercentage());
                    }
                    row.createCell(19).setCellValue(record.getStatus().toString());
                }
            }

            try (FileOutputStream stream = new FileOutputStream(outPath.toFile())) {
                workbook.write(stream);
            }
        }
        System.out.println("Report made: " + outPath);
    }

    /**
     * Checks the written report, then checks that a changed copy is caught.
     * Messages never include a seat number or a name.
     */
    private static void checkReport(Path path, Map<String, List<AttendanceRecord>> data) throws IOException {
        try (java.io.InputStream in = Files.newInputStream(path);
             Workbook workbook = WorkbookFactory.create(in)) {
            check(workbook.getNumberOfSheets() == 3, "the workbook has three sheets");
            for (int i = 0; i < SHEETS.length; i++) {
                check(SHEETS[i].equals(workbook.getSheetName(i)), "sheet " + (i + 1) + " is " + SHEETS[i]);
                Sheet sheet = workbook.getSheet(SHEETS[i]);
                int students = data.get(SHEETS[i]).size();
                check(sheet.getLastRowNum() == students + 1,
                        SHEETS[i] + " has " + students + " student rows");
                String problem = findProblem(sheet, data.get(SHEETS[i]));
                check(problem == null, problem == null
                        ? SHEETS[i] + " seats, names, marks, totals, % and status match"
                        : problem);
            }
        }

        // Make a copy with 1 added to R3 (first total) on Y2_A. It must be caught.
        Path copy = path.resolveSibling("demo_copy.xlsx");
        try (java.io.InputStream in = Files.newInputStream(path);
             Workbook workbook = WorkbookFactory.create(in);
             FileOutputStream out = new FileOutputStream(copy.toFile())) {
            Row row = workbook.getSheet("Y2_A").getRow(2);
            row.getCell(17).setCellValue(row.getCell(17).getNumericCellValue() + 1);
            workbook.write(out);
        }
        try (java.io.InputStream in = Files.newInputStream(copy);
             Workbook workbook = WorkbookFactory.create(in)) {
            String problem = findProblem(workbook.getSheet("Y2_A"), data.get("Y2_A"));
            System.out.println("Changed copy: FAIL - " + problem);
            check("Y2_A, R3: total mismatch".equals(problem), "the changed total is caught");
        }
    }

    /** Returns the first problem on a sheet, or null if every row is correct. */
    private static String findProblem(Sheet sheet, List<AttendanceRecord> records) {
        for (int i = 0; i < records.size(); i++) {
            AttendanceRecord record = records.get(i);
            Row row = sheet.getRow(i + 2);
            String place = sheet.getSheetName() + ", ";
            int excelRow = i + 3;
            if (row == null) {
                return place + "row " + excelRow + ": row missing";
            }

            // Privacy: only invented seats and names may be in the report.
            String seat = text(row, 0);
            String name = text(row, 1);
            if (!seat.matches("S-\\d{3}") || !name.matches("Student \\d+")) {
                return place + "row " + excelRow + ": non-dummy data";
            }
            if (!seat.equals(record.getStudent().getSeatNo())) {
                return place + "A" + excelRow + ": seat mismatch";
            }
            if (!name.equals(record.getStudent().getName())) {
                return place + "B" + excelRow + ": name mismatch";
            }
            for (int lecture = 1; lecture <= 15; lecture++) {
                if (!sameNumber(row, 1 + lecture, record.getMark(lecture))) {
                    return place + "row " + excelRow + ": lecture " + lecture + " mismatch";
                }
            }
            if (!sameNumber(row, 17, record.getTotal())) {
                return place + "R" + excelRow + ": total mismatch";
            }
            if (!sameNumber(row, 18, record.getPercentage())) {
                return place + "S" + excelRow + ": percentage mismatch";
            }
            if (!record.getStatus().toString().equals(text(row, 19))) {
                return place + "T" + excelRow + ": status mismatch";
            }
        }
        return null;
    }

    /** Reads a cell as text; a missing or blank cell gives "". */
    private static String text(Row row, int column) {
        return FORMATTER.formatCellValue(row.getCell(column));
    }

    /** An empty cell is correct only when no value is expected. */
    private static boolean sameNumber(Row row, int column, Number expected) {
        if (expected == null) {
            return row.getCell(column) == null;
        }
        return row.getCell(column) != null
                && row.getCell(column).getNumericCellValue() == expected.doubleValue();
    }

    // -------------------------------------------------------------------- helpers

    private static File makeFile(Path folder, String fileName, String sheetName, String[][] students)
            throws IOException {
        try (Workbook workbook = new HSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(sheetName);
            for (int i = 0; i < students.length; i++) {
                Row row = sheet.createRow(7 + i);
                row.createCell(2).setCellValue(students[i][0]); // column C: seat
                row.createCell(3).setCellValue(students[i][1]); // column D: name
            }
            File file = folder.resolve(fileName).toFile();
            try (FileOutputStream out = new FileOutputStream(file)) {
                workbook.write(out);
            }
            return file;
        }
    }

    private interface Action {
        void run() throws Exception;
    }

    private static void expectRejected(Action action, String description) throws Exception {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            check(true, description);
            return;
        }
        throw new AssertionError("FAILED: " + description);
    }

    private static void check(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError("FAILED: " + description);
        }
        checks++;
        System.out.println("PASS: " + description);
    }

    private static void deleteFolder(Path folder) throws IOException {
        try (var paths = Files.list(folder)) {
            for (Path p : (Iterable<Path>) paths::iterator) {
                Files.deleteIfExists(p);
            }
        }
        Files.deleteIfExists(folder);
    }
}