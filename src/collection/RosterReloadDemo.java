package collection;

import domain.SectionName;
import domain.Student;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import pilot.b09.student.CsvStudentRepository;
import pilot.b09.student.StudentRepository;

/**
 * Shows that a class roster survives a restart.
 *
 * <p>The demo sorts a synthetic roster by seat number, saves it with B09's
 * {@link CsvStudentRepository}, loads it again and fills a new {@link Register}.
 * It uses synthetic data only and prints counts only. The file is created in a
 * temporary folder and removed at the end, so no office data is kept.
 */
public final class RosterReloadDemo {

    private RosterReloadDemo() {
    }

    public static void main(String[] args) throws IOException {
        List<Student> roster = syntheticRoster();

        // 1. Sort by seat number.
        roster.sort(Comparator.comparing(Student::getSeatNo));
        checkSortedBySeat(roster);

        Path folder = Files.createTempDirectory("b03-roster-reload");
        Path file = folder.resolve("synthetic-roster.csv");

        try {
            // 2. Save, then load again as if the application had restarted.
            StudentRepository repository = new CsvStudentRepository(file);
            repository.save(roster);
            List<Student> loaded = new CsvStudentRepository(file).load();

            // 3. Check list size and order.
            check(loaded.size() == roster.size(),
                    "loaded list has the same size as the saved list");
            for (int i = 0; i < roster.size(); i++) {
                check(roster.get(i).getSeatNo().equals(loaded.get(i).getSeatNo()),
                        "position " + (i + 1) + " keeps its seat number");
            }

            // 4. Fill a new register and match every seat to the same student data.
            Register register = new Register();
            for (Student student : loaded) {
                check(register.add(student), "seat added to the new register");
            }
            check(register.getAll().length == roster.size(),
                    "new register has the same size as the saved list");

            for (Student original : roster) {
                Student restored = register.findBySeatNo(original.getSeatNo());
                check(restored != null, "seat found in the new register");
                check(original.getName().equals(restored.getName()),
                        "same name for the seat");
                check(original.getSectionName() == restored.getSectionName(),
                        "same section for the seat");
                check(Objects.equals(original.getEnrolmentNo(), restored.getEnrolmentNo()),
                        "same optional enrolment number for the seat");
            }

            // 5. Reject spaced seat numbers, then edit, delete, save and reload.
            for (String spaced : new String[]{"S-001\u2003", "\u2003S-001"}) {
            boolean rejected = false;
            try {
                register.removeBySeatNo(spaced);
                } 
            catch (IllegalArgumentException e) {
                rejected = true;
                }
            check(rejected, "seat with U+2003 is rejected");
            }
            check("Ali Raza".equals(register.findBySeatNo("S-001").getName()),
            "record stays intact");

            check(register.update(new Student("S-001", "Demo One", SectionName.A, "000001")),
            "S-001 renamed");
            check(register.removeBySeatNo("S-002"), "S-002 deleted");

            List<Student> edited = new ArrayList<>(register.getStudents());
            edited.sort(Comparator.comparing(Student::getSeatNo));
            repository.save(edited);
            List<Student> reloaded = new CsvStudentRepository(file).load();

            check(reloaded.size() == 5, "five students after reload");
            check(reloaded.stream().noneMatch(s -> s.getSeatNo().equals("S-002")),
            "S-002 is absent");
            Student first = reloaded.get(0);
            check(first.getSeatNo().equals("S-001")
            && first.getName().equals("Demo One")
            && first.getSectionName() == SectionName.A
            && "000001".equals(first.getEnrolmentNo()),
            "first row is correct");

            System.out.println();
            System.out.println("Students saved:    " + roster.size());
            System.out.println("Students loaded:   " + loaded.size());
            System.out.println("Register size:     " + register.getAll().length);
            System.out.println("Checks passed:     " + checks);
            System.out.println("ROSTER RELOAD DEMO PASSED");
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(folder);
        }
    }

    /** Synthetic students in a deliberately unsorted order. */
    private static List<Student> syntheticRoster() {
        List<Student> roster = new ArrayList<>();
        roster.add(new Student("S-006", "Zara Ahmed", SectionName.C, "000123"));
        roster.add(new Student("S-002", "Bilal, Khan", SectionName.A));
        roster.add(new Student("S-005", "Hina \"Hani\" Raza", SectionName.B, "E-2026-5"));
        roster.add(new Student("S-001", "Ali Raza", SectionName.A, "000001"));
        roster.add(new Student("S-004", "Sara Noor", SectionName.C));
        roster.add(new Student("S-003", "Umar Farooq", SectionName.B));
        return roster;
    }

    private static void checkSortedBySeat(List<Student> roster) {
        for (int i = 1; i < roster.size(); i++) {
            check(roster.get(i - 1).getSeatNo().compareTo(roster.get(i).getSeatNo()) < 0,
                    "roster is sorted by seat number");
        }
    }

    private static int checks = 0;

    private static void check(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError("FAILED: " + description);
        }
        checks++;
    }
}
