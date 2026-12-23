package collection;

import domain.Section;
import domain.SectionName;
import domain.Student;
import java.util.HashSet;

public class RegisterDemo {
    public static void testSnapshots(Register register) {
        Student[] arrayCopy = register.getAll();
        HashSet<Student> setCopy = register.getStudents();

        System.out.println("original size = " + register.getAll().length);
        System.out.println("Array copy size = " + arrayCopy.length);
        System.out.println("HashSet copy size = " + setCopy.size());

        // change the returned array
        if (arrayCopy.length > 0) {
            arrayCopy[0] = null;
        }

        // change the returned hashset
        setCopy.clear();

        // check the original register is unchanged
        System.out.println("original size after changes = " + register.getAll().length);
    }

    public static void testintegration(Student[] roster) {
        Register register = new Register();
        for (Student s : roster) {
            register.add(s);
        }
        System.out.println("roster size : " + roster.length);
        System.out.println("register size : " + register.getAll().length);
        int count = 0;
        for (Student s : register) {
            count++;
        }
        System.out.println("iterator count: " + count);
    }

    private static int checks = 0;

    public static void main(String[] args) {
        Register register = new Register();
        register.add(new Student("S-001", "Ali Raza", SectionName.A));
        register.add(new Student("S-002", "Sara Noor", SectionName.A));
        register.add(new Student("S-003", "Umar Farooq", SectionName.B, "000123"));

        testSnapshots(register);
        testintegration(register.getAll());

        testDuplicatesAndLookup();
        testCopies();
        testUpdateAndRemoval();
        testCourse();
        testAttendanceRecord();

        System.out.println();
        System.out.println("Checks passed: " + checks);
        System.out.println("REGISTER DEMO PASSED");
    }

    private static void testDuplicatesAndLookup() {
        Register register = new Register();
        check(register.add(new Student("S-001", "Ali Raza", SectionName.A)), "add new seat");
        check(!register.add(new Student("S-001", "Someone Else", SectionName.B)),
                "duplicate seat is refused");
        check(register.getAll().length == 1, "duplicate did not change the size");
        check(register.findBySeatNo("S-001").getName().equals("Ali Raza"), "lookup by seat");
        check(register.findBySeatNo("S-999") == null, "unknown seat gives null");
        check(register.searchByName("raza").length == 1, "name search ignores case");
        expect(IllegalArgumentException.class, () -> register.add(null), "null student rejected");
        expect(IllegalArgumentException.class, () -> register.findBySeatNo(" S-001"),
                "seat with a leading space rejected");
    }

    private static void testCopies() {
        Register register = new Register();
        register.add(new Student("S-001", "Ali Raza", SectionName.A));
        register.add(new Student("S-002", "Sara Noor", SectionName.A));

        Student[] array = register.getAll();
        array[0] = null;
        HashSet<Student> set = register.getStudents();
        set.clear();
        check(register.getAll().length == 2, "changing the returned copies leaves the register unchanged");
        check(register.getAll()[0] != null && register.getAll()[1] != null,
                "returned array holds no nulls after the copy was changed");
    }

    private static void testUpdateAndRemoval() {
        Register register = new Register();
        register.add(new Student("S-001", "Ali Raza", SectionName.A));
        register.add(new Student("S-002", "Sara Noor", SectionName.A));

        check(register.update(new Student("S-001", "Ali R. Khan", SectionName.B, "000777")),
                "update an existing seat returns true");
        Student updated = register.findBySeatNo("S-001");
        check(updated.getName().equals("Ali R. Khan") && updated.getSectionName() == SectionName.B
                && "000777".equals(updated.getEnrolmentNo()), "update replaced all fields");
        check(register.getAll().length == 2, "update keeps the size");
        check(!register.update(new Student("S-404", "Nobody", SectionName.C)),
                "update of an unknown seat returns false");
        check(register.findBySeatNo("S-404") == null, "failed update adds nothing");

        check(register.removeBySeatNo("S-002"), "remove an existing seat returns true");
        check(register.findBySeatNo("S-002") == null, "removed seat is gone");
        check(!register.removeBySeatNo("S-002"), "removing it again returns false");
        check(register.getAll().length == 1, "size after removal");
        expect(IllegalArgumentException.class, () -> register.removeBySeatNo(null),
                "null seat rejected by removeBySeatNo");
    }

    private static void testCourse() {
        Course course = new Course("CS-352", "Object Oriented Programming", "outline.pdf");
        check(course.getCourseCode().equals("CS-352") && course.getTitle().startsWith("Object")
                && course.getOutlineFile().equals("outline.pdf"), "Course getters");
        expect(IllegalArgumentException.class, () -> new Course(" ", "T", "o.pdf"), "blank course code rejected");
        expect(IllegalArgumentException.class, () -> new Course("C", null, "o.pdf"), "null title rejected");
        expect(IllegalArgumentException.class, () -> new Course("C", "T", ""), "blank outline rejected");
    }

    private static void testAttendanceRecord() {
        Course course = new Course("CS-352", "Object Oriented Programming", "outline.pdf");
        Section section = new Section("CS-352", 2, 1, SectionName.A);
        Student student = new Student("S-001", "Ali Raza", SectionName.A);

        // Missing mark: the record is not complete.
        AttendanceRecord partial = new AttendanceRecord(student, course, section, 20);
        for (int lecture = 1; lecture <= 19; lecture++) {
            partial.mark(lecture, 1);
        }
        check(partial.getMark(20) == null, "unmarked lecture stays null");
        check(partial.getPercentage() == null, "percentage is null while a mark is missing");
        check(partial.getStatus() == AttendanceRecord.Status.INCOMPLETE, "missing mark gives INCOMPLETE");

        // Correction: a mark can be changed.
        partial.mark(20, 0);
        check(partial.getTotal() == 19, "total counts only present lectures");
        partial.mark(20, 1);
        check(partial.getTotal() == 20 && partial.getPercentage() == 100.0, "correction changes the total");

        // 60%: form and fee.
        AttendanceRecord sixty = recordWithPresent(student, course, section, 20, 12);
        check(sixty.getPercentage() == 60.0, "12 of 20 is 60%");
        check(sixty.getStatus() == AttendanceRecord.Status.FORM_AND_FEE_REQUIRED,
                "60% needs form and fee");

        // 75%: eligible.
        AttendanceRecord seventyFive = recordWithPresent(student, course, section, 20, 15);
        check(seventyFive.getPercentage() == 75.0, "15 of 20 is 75%");
        check(seventyFive.getStatus() == AttendanceRecord.Status.ELIGIBLE, "75% is eligible");

        // Below 60%.
        AttendanceRecord low = recordWithPresent(student, course, section, 20, 11);
        check(low.getStatus() == AttendanceRecord.Status.NOT_ELIGIBLE, "55% is not eligible");

        expect(IllegalArgumentException.class, () -> partial.mark(21, 1), "lecture 21 rejected");
        expect(IllegalArgumentException.class, () -> partial.mark(1, 2), "mark other than 0 or 1 rejected");
        expect(IllegalArgumentException.class,
                () -> new AttendanceRecord(student, course, new Section("OTHER", 2, 1, SectionName.A), 20),
                "course and section codes must match");
    }

    private static AttendanceRecord recordWithPresent(
            Student student, Course course, Section section, int lectures, int present) {
        AttendanceRecord record = new AttendanceRecord(student, course, section, lectures);
        for (int lecture = 1; lecture <= lectures; lecture++) {
            record.mark(lecture, lecture <= present ? 1 : 0);
        }
        return record;
    }

    private static void check(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError("FAILED: " + description);
        }
        checks++;
        System.out.println("PASS: " + description);
    }

    private static void expect(Class<? extends RuntimeException> type, Runnable action, String description) {
        try {
            action.run();
        } catch (RuntimeException e) {
            if (type.isInstance(e)) {
                checks++;
                System.out.println("PASS: " + description);
                return;
            }
            throw new AssertionError("FAILED: " + description + " - wrong exception " + e);
        }
        throw new AssertionError("FAILED: " + description + " - no exception");
    }
}
