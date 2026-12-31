package semester.data;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.Comparator;
import semester.rules.A01;

/** Integration checks, not a substitute for the student rule tests. Run from rating-app/. */
public final class AdapterChecks {
    private static int passed;
    private static final Path DEMO = Path.of("handoff/semester/demo");

    private static void check(String what, boolean ok) {
        if (!ok) throw new AssertionError(what);
        System.out.println("PASS " + what);
        passed++;
    }

    private static void rejects(Path dir, String id, String message) throws IOException {
        try {
            CourseData.load(dir, id, A01::evaluate);
            throw new AssertionError("Expected rejection: " + message);
        } catch (IOException ex) {
            if (!ex.getMessage().contains(message)) throw ex;
            check("rejected: " + message, true);
        }
    }

    public static void main(String[] args) throws IOException {
        CourseData a = CourseData.load(DEMO, "alpha", A01::evaluate);
        CourseData b = CourseData.load(DEMO, "beta", A01::evaluate);
        check("B09 roster order", a.seats().equals(List.of("S01", "S02")));
        check("quoted name and leading zeros", a.name("S01").equals("Demo, Kim")
                && a.view().getStudent(0).getEnrolmentNo().equals("000001"));
        check("C04 matrix and view", a.matrix().rows() == 2 && a.view().cols() == 4
                && a.view().getColumnIds().equals(List.of("mid", "project", "exam", "participation")));
        check("A01 marks joined by seat, not by file order", a.marks("S01").equals(new Marks(20, 21, 24, 15)));
        check("blank exam remains missing", a.view().get(1, 2) == null && a.marks("S02").exam() == null);
        check("same seat, different class", !a.key().equals(b.key()) && b.marks("S01").exam() == null
                && b.name("S01").equals("Demo Noor") && b.seats().size() == 1);
        rejects(DEMO, "lab", "BLOCKED: unsupported section LAB-7");
        rejects(DEMO, "absent", "BLOCKED: unknown class alias");

        // Only edit fresh synthetic files; never modify the distributed demo.
        Path temp = Files.createTempDirectory("cs352-c04-");
        try {
            Path manifest = temp.resolve("classes.tsv");
            Path roster = temp.resolve("test.csv");
            Path marks = temp.resolve("scores.csv");
            String header = Files.readAllLines(DEMO.resolve("classes.tsv")).get(0);
            String spec = "other\tCS-901\t2031-32\t4\t8\tC\ttest.csv\tscores.csv";
            Files.write(manifest, List.of(header, spec));
            String student = "S03,Example,C,003";
            Files.write(roster, List.of("seatNo,name,sectionName,enrolmentNo", student));
            String columns = "seat,name,mid,project,exam,participation";
            String good = "S03,Example,1,2,0,4";
            Files.write(marks, List.of(columns, good));
            CourseData c = CourseData.load(temp, "other", A01::evaluate);
            check("new term and real zero", c.key().equals(new CourseKey("CS-901", "2031-32", 4, 8, "C"))
                    && c.marks("S03").exam() == 0);
            Files.write(marks, List.of(columns, good, good));
            rejects(temp, "other", "Duplicate marks row");
            Files.write(marks, List.of(columns, "S03,Other,1,2,0,4"));
            rejects(temp, "other", "Roster mismatch");
            Files.write(marks, List.of(columns, "S03,Example,1,2,BAD,4"));
            rejects(temp, "other", "Invalid exam");
            Files.write(marks, List.of(columns));
            rejects(temp, "other", "Missing marks row");
            Files.write(marks, List.of(columns, good));
            Files.write(roster, List.of("seatNo,name,sectionName,enrolmentNo", "S03,Example,A,003"));
            rejects(temp, "other", "Roster section mismatch");
            Files.delete(roster);
            rejects(temp, "other", "BLOCKED: missing");
            Files.write(manifest, List.of(header, spec, spec));
            rejects(temp, "other", "Duplicate class or alias");
        } finally {
            try (var paths = Files.walk(temp)) {
                for (Path file : paths.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(file);
            }
        }
        System.out.println("ADAPTER PASS " + passed + " | FAIL 0");
    }
}
