package pilot.b09.student;

import domain.SectionName;
import domain.Student;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Supplied B09 office-roster demonstration using two invented students.
 * At day end: run Main save. After this process ends: run Main load.
 * B09 implements StudentRepository and CsvStudentRepository using the Word guide.
 * The same storage methods serve any supplied roster; the test driver checks
 * 0, 1, 2 and 200 students independently of this readable demonstration.
 */
public final class Main {
    private Main() { }

    public static void main(String[] args) throws IOException {
        // The office chooses to save today's roster or reopen its saved roster.
        // The default is "save". Run with "load" to reopen without creating students.
        if (args.length > 1 || (args.length == 1
                && !args[0].equals("save") && !args[0].equals("load"))) {
            throw new IllegalArgumentException("Use Main save or Main load");
        }
        boolean saveDemo = args.length == 0 || args[0].equals("save");

        // This path identifies the office's demo roster on disk.
        Path rosterFile = Path.of("data", "B09_demo_students.csv");
        // Main chooses CSV storage; the rest of Main uses the repository interface.
        StudentRepository studentFile = new CsvStudentRepository(rosterFile);

        if (saveDemo) {
            Files.createDirectories(rosterFile.getParent());
            // A02 supplies Student and SectionName; both identities below are invented.
            List<Student> students = new ArrayList<>();
            students.add(new Student("B26000000001", "Ali Demo", SectionName.B, "000123"));
            students.add(new Student("B26000000002", "Sara Demo", SectionName.B));
            // Day end: save the whole list. The first enrolment keeps its leading zeros.
            studentFile.save(students);
            System.out.println("Saved " + students.size() + " students to " + rosterFile);
        }

        // Reopen the file. Running "Main load" in a new process models the next morning.
        List<Student> restoredStudents = studentFile.load();
        System.out.println("Loaded " + restoredStudents.size() + " students.");
        displayStudents(restoredStudents);
    }

    // Main's own display helper prints the restored list for the office to inspect.
    private static void displayStudents(List<Student> students) {
        System.out.println("Seat number | Name | Section | Enrolment");
        for (Student student : students) {
            String enrolment = student.getEnrolmentNo() == null
                    ? "Not recorded" : student.getEnrolmentNo();
            System.out.printf("%s | %s | %s | %s%n", student.getSeatNo(),
                    student.getName(), student.getSectionName(), enrolment);
        }
    }
}
