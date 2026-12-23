package pilot.b08.report;

import domain.Faculty;
import domain.FacultyType;
import domain.SectionName;
import domain.Student;
import domain.midterm.Mid;
import domain.midterm.MidtermRecord;
import domain.project.Contribution;
import domain.project.Project;
import domain.project.ProjectRecord;
import domain.project.ProjectSubmission;
import domain.project.Team;
import domain.reflection.ReflectionQuestion;
import domain.reflection.SelfReflection;
import domain.reflection.StudentPortfolio;

import pilot.c04.assessment.*;

import java.io.File;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

public final class DemoData {

    public static AssessmentMatrix createAssessmentMatrix() {

        Student amna = new Student(
                "B25110006024", "Amna Rehman", SectionName.B);

        Student areeba = new Student(
                "B25110006027", "Areeba Sarki", SectionName.B);

        Student mariam = new Student(
                "B25110006073", "Mariam Imran", SectionName.B);

        String courseCode = "CS-352";
        String semester = "2026-Semester-II";

        Schedule schedule = new Schedule(
                LocalDateTime.of(2026, 11, 23, 9, 0),
                LocalDateTime.of(2026, 11, 24, 17, 0));

        Faculty teacher = new Faculty(
                "HUMERA_TARIQ",
                "Humera Tariq",
                "Assistant Professor",
                FacultyType.PERMANENT);

        // A1: Reflection
        Reflection reflection = new Reflection(
                "A1", courseCode, semester,
                SectionName.B, Purpose.FORMATIVE, schedule);

        StudentPortfolio amnaForm = new StudentPortfolio(
                amna.getSeatNo(),
                courseCode,
                semester,
                "demo/amna-reflection",
                new SelfReflection(Map.of(
                        ReflectionQuestion.CONSULTATIONS, "None",
                        ReflectionQuestion.CODING_STRENGTH, "Positive",
                        ReflectionQuestion.EXPECTED_MIDTERM_GRADE, "B"
                ), "Demo only"));

        StudentPortfolio mariamForm = new StudentPortfolio(
                mariam.getSeatNo(),
                courseCode,
                semester,
                "demo/mariam-reflection",
                new SelfReflection(Map.of(
                        ReflectionQuestion.CONSULTATIONS, "Once",
                        ReflectionQuestion.KEY_ISSUE, "Attendance",
                        ReflectionQuestion.READING_HABIT, "Videos",
                        ReflectionQuestion.CODING_STRENGTH, "Struggling",
                        ReflectionQuestion.EXPECTED_MIDTERM_GRADE, "C"
                ), "Demo only"));

        // A2: Real C06 Midterm
        Mid midterm = new Mid(
                "A2",
                courseCode,
                semester,
                SectionName.B,
                Purpose.SUMMATIVE,
                schedule,
                25.0,
                teacher,
                new File("out/C06/mid-paper.txt"));

        // A3: Real C07 Project
        Project project = new Project(
                "A3",
                courseCode,
                semester,
                SectionName.B,
                Purpose.BOTH,
                schedule,
                "Team project",
                20.0,
                teacher,
                "https://example.org/demo/project-brief");

        Team team = new Team(
                "B02-DEMO-TEAM",
                List.of(amna, areeba, mariam));

        ProjectSubmission submission = new ProjectSubmission(
                project,
                team,
                "https://example.org/demo/C07/submission-v1",
                LocalDateTime.of(2026, 11, 24, 16, 0));

        // A4: Lab remains a demo-only example.
        ExampleActivity lab = new ExampleActivity(
                "A4", "Lab", schedule);

        List<Assessment> activities = List.of(
                reflection, midterm, project, lab);

        List<AssessmentRecord> records = List.of(

                // A1 Reflection
                new ReflectionRecord(
                        amna, reflection, amnaForm, null),

                new ReflectionRecord(
                        mariam, reflection, mariamForm, null),

                // A2 C06 Midterm
                new MidtermRecord(
                        amna, midterm, 18.0,
                        new File("out/C06/amna-script.txt")),

                new MidtermRecord(
                        areeba, midterm, 0.0,
                        new File("out/C06/areeba-script.txt")),

                // A3 C07 Project
                new ProjectRecord(
                        amna, submission,
                        EnumSet.of(Contribution.COORDINATION),
                        18.0),

                new ProjectRecord(
                        areeba, submission,
                        EnumSet.of(Contribution.IMPLEMENTATION),
                        null),

                new ProjectRecord(
                        mariam, submission,
                        EnumSet.of(Contribution.TESTING),
                        0.0),

                // A4 Example Lab records
                new ExampleRecord(
                        amna, lab, "8/10 · 80%"),

                new ExampleRecord(
                        mariam, lab, "0/10 · 0%")
        );

        return new AssessmentMatrix(
                courseCode,
                semester,
                SectionName.B,
                List.of(amna, areeba, mariam),
                activities,
                records);
    }

    public static void registerFormatters(
            AssessmentViewer assessmentViewer) {

        assessmentViewer.addFormatter(new ReflectionFormatter());
        assessmentViewer.addFormatter(new MidtermRecordFormatter());
        assessmentViewer.addFormatter(new ProjectRecordFormatter());
        assessmentViewer.addFormatter(new ExampleRecordFormatter());
    }

    private static final class ReflectionFormatter
            implements RecordFormatter {

        @Override
        public boolean supports(AssessmentRecord record) {
            return record instanceof ReflectionRecord;
        }

        @Override
        public String format(AssessmentRecord record) {
            return "Received";
        }
    }

    private static final class ExampleRecordFormatter
            implements RecordFormatter {

        @Override
        public boolean supports(AssessmentRecord record) {
            return record instanceof ExampleRecord;
        }

        @Override
        public String format(AssessmentRecord record) {
            return ((ExampleRecord) record).displayText;
        }
    }

    private static final class ExampleActivity extends Direct {

        private final String name;

        private ExampleActivity(
                String id, String name, Schedule schedule) {

            super(id, "CS-352", "2026-Semester-II",
                    SectionName.B, Purpose.BOTH, schedule);

            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    private static final class ExampleRecord
            extends AssessmentRecord {

        private final String displayText;

        private ExampleRecord(
                Student student,
                Assessment assessment,
                String displayText) {

            super(student, assessment);
            this.displayText = displayText;
        }

        @Override
        public String getEvidenceReference() {
            return "demo-only";
        }
    }
}
