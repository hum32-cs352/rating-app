package pilot.b08.report;

import domain.SectionName;
import domain.Student;
import domain.reflection.ReflectionQuestion;
import domain.reflection.SelfReflection;
import domain.reflection.StudentPortfolio;
import pilot.c04.assessment.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * SUPPLIED TEST SETUP, not production midterm/project/lab code.
 * A1 uses the existing B05/C04 reflection classes. A2-A4 use private test doubles
 * so B08 can demonstrate column growth before the other teams' modules arrive.
 * The marks/ratings below are example text; this file does not calculate grades.
 * Replace these doubles with the owning teams' real activities, records and
 * RecordFormatter adapters during integration. Do not rename these as Mid/Project.
 */
public final class DemoData {
    public static AssessmentMatrix createAssessmentMatrix() {
        Student amna = new Student("B25110006024", "Amna Rehman", SectionName.B);
        Student areeba = new Student("B25110006027", "Areeba Sarki", SectionName.B);
        Student mariam = new Student("B25110006073", "Mariam Imran", SectionName.B);
        String courseCode = "CS-352";
        String semester = "2026-Semester-II";
        Schedule schedule = new Schedule(LocalDateTime.of(2026, 11, 23, 9, 0),
                                         LocalDateTime.of(2026, 11, 24, 17, 0));
        Reflection reflection = new Reflection("A1", courseCode, semester,
            SectionName.B, Purpose.FORMATIVE, schedule);
        StudentPortfolio amnaForm = new StudentPortfolio(amna.getSeatNo(),
            courseCode, semester, "demo/amna-reflection", new SelfReflection(Map.of(
                ReflectionQuestion.CONSULTATIONS, "None",
                ReflectionQuestion.CODING_STRENGTH, "Positive",
                ReflectionQuestion.EXPECTED_MIDTERM_GRADE, "B"), "Demo only"));
        StudentPortfolio mariamForm = new StudentPortfolio(mariam.getSeatNo(),
            courseCode, semester, "demo/mariam-reflection", new SelfReflection(Map.of(
                ReflectionQuestion.CONSULTATIONS, "Once",
                ReflectionQuestion.KEY_ISSUE, "Attendance",
                ReflectionQuestion.READING_HABIT, "Videos",
                ReflectionQuestion.CODING_STRENGTH, "Struggling",
                ReflectionQuestion.EXPECTED_MIDTERM_GRADE, "C"), "Demo only"));

        ExampleActivity midterm = new ExampleActivity("A2", "Midterm", schedule);
        ExampleActivity project = new ExampleActivity("A3", "Project", schedule);
        ExampleActivity lab = new ExampleActivity("A4", "Lab", schedule);
        List<Assessment> activities = List.of(reflection, midterm, project, lab);
        List<AssessmentRecord> records = List.of(
            new ReflectionRecord(amna, reflection, amnaForm, null),
            new ReflectionRecord(mariam, reflection, mariamForm, null),
            new ExampleRecord(amna, midterm, "18/25 · 72% · Good"),
            new ExampleRecord(areeba, midterm, "0/25 · 0% · Below-Average"),
            new ExampleRecord(amna, project, "18/20 · 90%"),
            new ExampleRecord(areeba, project, "Pending marking"),
            new ExampleRecord(amna, lab, "8/10 · 80%"),
            new ExampleRecord(mariam, lab, "0/10 · 0%")
        );
        return new AssessmentMatrix(courseCode, semester, SectionName.B,
            List.of(amna, areeba, mariam), activities, records);
    }

    public static void registerFormatters(AssessmentViewer assessmentViewer) {
        assessmentViewer.addFormatter(new ReflectionFormatter());
        assessmentViewer.addFormatter(new ExampleRecordFormatter());
    }

    private static final class ReflectionFormatter implements RecordFormatter {
        public boolean supports(AssessmentRecord record) {
            return record instanceof ReflectionRecord;
        }
        public String format(AssessmentRecord record) { return "Received"; }
    }

    private static final class ExampleRecordFormatter implements RecordFormatter {
        public boolean supports(AssessmentRecord record) {
            return record instanceof ExampleRecord;
        }
        public String format(AssessmentRecord record) {
            return ((ExampleRecord) record).displayText;
        }
    }

    private static final class ExampleActivity extends Direct {
        private final String name;
        private ExampleActivity(String id, String name, Schedule schedule) {
            super(id, "CS-352", "2026-Semester-II", SectionName.B, Purpose.BOTH, schedule);
            this.name = name;
        }
        public String getName() { return name; }
    }

    private static final class ExampleRecord extends AssessmentRecord {
        private final String displayText;
        private ExampleRecord(Student student, Assessment assessment, String displayText) {
            super(student, assessment);
            this.displayText = displayText;
        }
        public String getEvidenceReference() { return "demo-only"; }
    }
}

    

