package semester.data;

import domain.SectionName;
import domain.Student;
import pilot.b09.student.CsvStudentRepository;
import pilot.c04.assessment.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Function;

/** Joins two CSV formats by seat within ONE configured class and exposes C04's read-only view. */
public final class CourseData {
    private static final String MANIFEST =
        "id\tcourse\tacademicYear\tstudyYear\tsemester\tsection\troster\tmarks";
    private static final String HEADER = "seat,name,mid,project,exam,participation";
    private static final List<String> COLUMNS = List.of("mid", "project", "exam", "participation");
    private final CourseKey key;
    private final AssessmentMatrix matrix;
    private final AssessmentView view;
    private final Map<String, Integer> rows = new HashMap<>();

    private CourseData(CourseKey key, AssessmentMatrix matrix) {
        this.key = key;
        this.matrix = matrix;
        this.view = new AssessmentView(matrix, COLUMNS);
        for (int i = 0; i < view.rows(); i++) rows.put(view.getRowIds().get(i), i);
    }

    public CourseKey key() { return key; }
    public AssessmentMatrix matrix() { return matrix; }
    public AssessmentView view() { return view; }
    public List<String> seats() { return view.getRowIds(); }
    public String name(String seat) { return view.getStudent(row(seat)).getName(); }
    public Marks marks(String seat) {
        int r = row(seat);
        return new Marks(points(r, 0), points(r, 1), points(r, 2), points(r, 3));
    }

    private int row(String seat) {
        Integer index = rows.get(seat);
        if (index == null) throw new IllegalArgumentException("Unknown seat in this class");
        return index;
    }

    private Integer points(int row, int col) {
        PointCell cell = (PointCell) view.get(row, col);
        return cell == null ? null : cell.value;
    }

    private record Spec(CourseKey key, String roster, String marks) {}

    private static Spec select(Path folder, String id) throws IOException {
        List<String> lines = Files.readAllLines(folder.resolve("classes.tsv"));
        if (lines.isEmpty() || !lines.get(0).equals(MANIFEST)) throw new IOException("Bad classes.tsv header");
        Map<String, Spec> byId = new HashMap<>();
        Set<CourseKey> used = new HashSet<>();
        for (int i = 1; i < lines.size(); i++) {
            String[] f = lines.get(i).split("\t", -1);
            if (f.length != 8 || Arrays.stream(f).anyMatch(s -> s.isBlank() || !s.equals(s.strip())))
                throw new IOException("Bad classes.tsv row " + (i + 1));
            CourseKey key;
            try {
                key = new CourseKey(f[1], f[2], Integer.parseInt(f[3]), Integer.parseInt(f[4]), f[5]);
            } catch (IllegalArgumentException ex) {
                throw new IOException("Invalid class key in row " + (i + 1));
            }
            if (!used.add(key) || byId.put(f[0], new Spec(key, f[6], f[7])) != null)
                throw new IOException("Duplicate class or alias in row " + (i + 1));
        }
        if (!byId.containsKey(id)) throw new IOException("BLOCKED: unknown class alias");
        return byId.get(id);
    }

    private static Path csv(Path folder, String file) throws IOException {
        if (!file.endsWith(".csv") || file.contains("/") || file.contains("\\") || file.contains(":"))
            throw new IOException("Expected a local .csv filename");
        Path path = folder.resolve(file);
        if (Files.isSymbolicLink(path) || !Files.isRegularFile(path))
            throw new IOException("BLOCKED: missing or unsupported input " + file);
        return path;
    }

    public static CourseData load(Path folder, String classId, Function<String,String> parseRow)
            throws IOException {
        Spec spec = select(folder, classId);
        CourseKey k = spec.key();
        SectionName section;
        try {
            section = SectionName.valueOf(k.section());
        } catch (IllegalArgumentException exc) {
            throw new IOException("BLOCKED: unsupported section " + k.section());
        }
        // B09 owns the roster format; A01 owns the six-field marks format.
        List<Student> roster = new CsvStudentRepository(csv(folder, spec.roster())).load();
        Map<String,Student> students = new HashMap<>();
        for (Student student : roster) {
            if (student.getSectionName() != section) throw new IOException("Roster section mismatch");
            students.put(student.getSeatNo(), student);
        }
        Path marksFile = csv(folder, spec.marks());
        List<String> lines = Files.readAllLines(marksFile);
        if (lines.isEmpty() || !HEADER.equals(lines.get(0))) throw new IOException("Bad marks header");

        // C04 requires a schedule. This is the demo import day, not a real exam date.
        LocalDateTime day = Files.getLastModifiedTime(marksFile).toInstant()
            .atZone(ZoneId.of("Asia/Karachi")).toLocalDate().atStartOfDay();
        Schedule imported = new Schedule(day, day.plusDays(1));
        String term = k.academicYear() + "/Y" + k.studyYear() + "/S" + k.semester();
        List<Assessment> criteria = new ArrayList<>();
        for (String column : COLUMNS)
            criteria.add(new Criterion(column, k.course(), term, section, imported));
        Set<String> seen = new HashSet<>();
        List<AssessmentRecord> cells = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            String parsed = parseRow.apply(lines.get(i));
            String[] f = parsed == null ? new String[0] : parsed.split("\\|", -1);
            if (f.length != 6) throw new IOException("Invalid marks row " + (i + 1));
            Student s = students.get(f[0]);
            if (s == null || !s.getName().equals(f[1])) throw new IOException("Roster mismatch in marks row " + (i + 1));
            if (!seen.add(f[0])) throw new IOException("Duplicate marks row " + (i + 1));
            for (int j = 0; j < criteria.size(); j++) {
                String value = f[j + 2];
                if (value.isEmpty()) continue; // Missing marks remain empty matrix cells.
                try {
                    if (!value.matches("[0-9]+")) throw new NumberFormatException();
                    cells.add(new PointCell(s, criteria.get(j), Integer.parseInt(value)));
                } catch (NumberFormatException ex) {
                    throw new IOException("Invalid " + COLUMNS.get(j) + " in marks row " + (i + 1));
                }
            }
        }
        if (seen.size() != roster.size()) throw new IOException("Missing marks row: use blank fields for pending marks");
        return new CourseData(k, new AssessmentMatrix(k.course(), term, section, roster, criteria, cells));
    }

    private static final class Criterion extends Direct {
        Criterion(String id, String course, String term, SectionName section, Schedule schedule) {
            super(id, course, term, section, Purpose.SUMMATIVE, schedule);
        }
        @Override public String getName() { return getId(); }
    }

    private static final class PointCell extends AssessmentRecord {
        final int value;
        PointCell(Student student, Assessment criterion, int value) {
            super(student, criterion);
            this.value = value;
        }
        @Override public String getEvidenceReference() {
            return getStudent().getSeatNo() + "/" + getAssessment().getId();
        }
    }
}
