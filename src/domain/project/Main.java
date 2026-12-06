package domain.project;

// A02 existing identity and teaching classes.
import domain.Faculty;
import domain.FacultyType;
import domain.SectionName;
import domain.Student;
// B05 existing reflection classes.
import domain.reflection.ReflectionMatrixView;
import domain.reflection.ReflectionQuestion;
import domain.reflection.SelfReflection;
import domain.reflection.StudentPortfolio;
// C04 existing assessment classes, including the Purpose enum.
import pilot.c04.assessment.Assessment;
import pilot.c04.assessment.AssessmentMatrix;
import pilot.c04.assessment.AssessmentRecord;
import pilot.c04.assessment.Purpose;
import pilot.c04.assessment.Reflection;
import pilot.c04.assessment.ReflectionRecord;
import pilot.c04.assessment.Schedule;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * C07 TEACHING PACK - REVISION 3 - 24 November 2026.
 * This supplied Main demonstrates the story and checks the implementation.
 * C07 implements Team, Project, ProjectSubmission, ProjectRecord and Contribution.
 * Put those five files and this Main.java in src/domain/project/.
 * Reuse A02, B05 and C04. Their classes and enums are not rewritten by C07.
 * The two private test helpers are defined immediately below, before main().
 * The required C07 API and validation rules are documented at the END of this file.
 *
 * Demo contributions, marks, dates and example.org links are invented test data.
 * This program stores links; it does not upload, download or verify documents.
 * Compile after C07 implements the five required files (JDK 17, repository root):
 * javac --release 17 -encoding UTF-8 -d out/C07 -sourcepath src src/domain/project/Main.java
 * java -cp out/C07 domain.project.Main
 */
public final class Main {
    private Main() { }

    /**
     * PROVIDED HELPER 1 - defined in this Main class, not imported.
     * The caller first evaluates a boolean condition and passes its result here.
     * true: print PASS. false: throw AssertionError and stop the demo.
     * static allows main() to call check(...) without creating a Main object.
     */
    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("FAIL: " + message);
        }
        System.out.println("[PASS] " + message);
    }

    /**
     * PROVIDED HELPER 2 - also belongs to this Main class.
     * Runnable is a Java interface for an action with a run() method.
     * An expression such as () -> new Team(...) supplies the action to try.
     * This helper expects IllegalArgumentException; otherwise the test fails.
     */
    private static void expectInvalid(Runnable action, String message) {
        try {
            action.run();
            throw new AssertionError("FAIL: accepted " + message);
        } catch (IllegalArgumentException expected) {
            System.out.println("[PASS] Rejected " + message);
        }
    }

    public static void main(String[] args) {
        // 1. Reuse A02 Student and build a real list of team mates.
        Student hafsa = new Student("B25110006049", "Hafsa Basit", SectionName.C);
        Student affan = new Student("B25110006082", "Muhammad Affan", SectionName.C);
        Student malaika = new Student("B25110006072", "Malaika Mushtaq", SectionName.C);
        // List is the declared type; ArrayList is its implementation.
        List<Student> teamMates = new ArrayList<>();
        teamMates.add(hafsa);
        teamMates.add(affan);
        teamMates.add(malaika);
        Team team = new Team("C07", teamMates);

        // 2. Faculty assigns one shared project activity.
        Faculty faculty = new Faculty("HUMERA_TARIQ", "Humera Tariq",
                "Assistant Professor", FacultyType.PERMANENT);
        Schedule schedule = new Schedule(LocalDateTime.of(2026, 11, 1, 9, 0),
                LocalDateTime.of(2026, 11, 30, 18, 0));
        String briefLink = "https://example.org/demo/project-brief";
        String submissionLink = "https://example.org/demo/C07/submission-v1";
        LocalDateTime submittedAt = LocalDateTime.of(2026, 11, 23, 12, 0);

        // Purpose is C04's existing enum: FORMATIVE, SUMMATIVE or BOTH.
        // The Project constructor passes it through Direct to Assessment.
        // BOTH and 20 marks are settings for this demo, not a university rule.
        Project project = new Project("A3", "CS-352",
                "2026-Semester-II", SectionName.C, Purpose.BOTH,
                schedule, "Team project", 20, faculty, briefLink);

        // 3. One shared project submission belongs to the team.
        ProjectSubmission projectSubmission = new ProjectSubmission(
                project, team, submissionLink, submittedAt);

        // 4. Each member has a record with one or more Contribution enum values.
        ProjectRecord hafsaRecord = new ProjectRecord(hafsa, projectSubmission,
                EnumSet.of(Contribution.COORDINATION), 18.0);
        ProjectRecord affanRecord = new ProjectRecord(affan, projectSubmission,
                EnumSet.of(Contribution.IMPLEMENTATION, Contribution.TESTING), 15.0);
        ProjectRecord malaikaRecord = new ProjectRecord(malaika, projectSubmission,
                EnumSet.of(Contribution.DESIGN, Contribution.DOCUMENTATION), null);


        // 5. Add Project to C04's overview while preserving B05 Reflection.
        // A1/A3 are activity IDs; this demo's array column indexes are 0/1.
        Reflection reflection = new Reflection("A1", "CS-352", "2026-Semester-II",
                SectionName.C, Purpose.FORMATIVE, schedule);
        StudentPortfolio form = new StudentPortfolio(hafsa.getSeatNo(), "CS-352",
                "2026-Semester-II", "Demo reflection form",
                new SelfReflection(Map.of(ReflectionQuestion.CONSULTATIONS, "None",
                        ReflectionQuestion.CODING_STRENGTH, "Positive"), ""));
        ReflectionRecord reflectionRecord = new ReflectionRecord(hafsa, reflection, form, null);
        List<Student> roster = team.getMembers();
        List<Assessment> columns = List.of(reflection, project);
        List<AssessmentRecord> records = List.of(reflectionRecord, hafsaRecord, affanRecord, malaikaRecord);
        AssessmentMatrix overview = new AssessmentMatrix("CS-352", "2026-Semester-II",
                SectionName.C, roster, columns, records);
        ReflectionMatrixView detail = new ReflectionMatrixView("CS-352", "2026-Semester-II",
                overview.getRowIds(), List.of(form));

        // 6. Print the story results before running the provided checks.
        System.out.println("=== C07 Project Overview (TEST DATA) ===");
        System.out.println("Team: " + team.getTeamId() + " | members: " + roster.size());
        System.out.println("Shared submission: " + projectSubmission.getSubmissionLink());
        System.out.println("Student | A1 Reflection | A3 Project | Contributions");
        for (int row = 0; row < overview.rows(); row++) {
            String reflectionState = "Missing";
            if (overview.get(row, 0) != null) {
                reflectionState = "Received";
            }
            ProjectRecord studentRecord = (ProjectRecord) overview.get(row, 1);
            String result;
            String categories;
            if (studentRecord == null) {
                result = "No individual record";
                categories = "-";
            } else {
                categories = EnumSet.copyOf(studentRecord.getContributions()).toString();
                if (studentRecord.getObtainedMarks() == null) {
                    result = "Pending marking";
                } else {
                    result = String.format(Locale.ROOT, "%.0f/%.0f | %.2f%%",
                            studentRecord.getObtainedMarks(),
                            studentRecord.getAssessment().getMaximumMarks(),
                            studentRecord.getPercentage());
                }
            }
            System.out.println(roster.get(row).getName() + " | " + reflectionState
                    + " | " + result + " | " + categories);
        }
        // 7. Provided checks. check() and expectInvalid() are defined above main().
        // == asks whether references point to the SAME object; && means all must hold.
        boolean oneSharedSubmission = hafsaRecord.getSubmission() == projectSubmission
                && affanRecord.getSubmission() == projectSubmission
                && malaikaRecord.getSubmission() == projectSubmission;
        check(oneSharedSubmission, "All three records share the team submission");
        check(affanRecord.getSubmission() == projectSubmission,
                "Affan uses the team submission");
        check(project.getPurpose() == Purpose.BOTH, "Reuse C04 Purpose.BOTH");
        check(hafsaRecord.getStudent() == hafsa && hafsaRecord.getAssessment() == project,
                "Reuse the A02 student and shared project");
        check(project.getAssignedBy() == faculty && projectSubmission.getTeam() == team,
                "Preserve faculty and team references");
        check(projectSubmission.getSubmittedAt().equals(submittedAt), "Retain submission time");
        check(hafsaRecord.getEvidenceReference().equals(submissionLink), "C04 evidence link");
        check(hafsaRecord.getPercentage() == 90.0 && affanRecord.getPercentage() == 75.0,
                "Different individual marks for the same team submission");
        check(malaikaRecord.getObtainedMarks() == null && malaikaRecord.getPercentage() == null,
                "Pending marking remains null");
        ProjectRecord zero = new ProjectRecord(malaika, projectSubmission,
                EnumSet.of(Contribution.DOCUMENTATION), 0.0);
        check(zero.getPercentage() == 0.0, "A recorded zero remains zero");

        teamMates.clear();
        check(team.getMembers().size() == 3 && team.getMembers().get(0) == hafsa,
                "Copy membership list; retain student references");
        try {
            team.getMembers().clear();
            throw new AssertionError("FAIL: membership list was mutable");
        } catch (UnsupportedOperationException expected) {
            System.out.println("[PASS] Membership snapshot is unmodifiable");
        }
        expectInvalid(() -> new Team("C07", List.of(hafsa, hafsa)), "Duplicate seat");
        expectInvalid(() -> new Team("C07", List.of()), "Empty team");
        Student outsider = new Student("DEMO-OUTSIDE", "Outside Student", SectionName.C);
        expectInvalid(() -> new ProjectRecord(outsider, projectSubmission,
                EnumSet.of(Contribution.TESTING), 10.0),
                "Student outside the team");
        Student wrongSection = new Student("DEMO-A", "Section A Student", SectionName.A);
        expectInvalid(() -> new ProjectSubmission(project,
                new Team("OTHER", List.of(wrongSection)), submissionLink, submittedAt),
                "Team from a different section");
        expectInvalid(() -> new ProjectRecord(hafsa, projectSubmission,
                EnumSet.of(Contribution.COORDINATION), -1.0),
                "Negative marks");
        expectInvalid(() -> new ProjectRecord(hafsa, projectSubmission,
                EnumSet.of(Contribution.COORDINATION), 21.0),
                "Marks above maximum");
        expectInvalid(() -> new ProjectRecord(hafsa, projectSubmission,
                EnumSet.of(Contribution.COORDINATION), Double.NaN),
                "Nonfinite marks");

        check(affanRecord.getContributions().equals(
                EnumSet.of(Contribution.IMPLEMENTATION, Contribution.TESTING)),
                "Two contribution categories for one member");
        Set<Contribution> entered = EnumSet.of(Contribution.DESIGN);
        entered.add(Contribution.DESIGN); // A set contains each category once.
        ProjectRecord snapshot = new ProjectRecord(malaika, projectSubmission, entered, null);
        entered.clear();
        check(snapshot.getContributions().equals(EnumSet.of(Contribution.DESIGN)),
                "Copy contribution set; repeated category counts once");
        try {
            snapshot.getContributions().clear();
            throw new AssertionError("FAIL: contributions were mutable");
        } catch (UnsupportedOperationException expected) {
            System.out.println("[PASS] Contribution snapshot is unmodifiable");
        }
        expectInvalid(() -> new ProjectRecord(hafsa, projectSubmission, null, 18.0),
                "Null contribution set");
        expectInvalid(() -> new ProjectRecord(hafsa, projectSubmission,
                EnumSet.noneOf(Contribution.class), 18.0), "Empty contribution set");
        Set<Contribution> withNull = new HashSet<>();
        withNull.add(Contribution.TESTING);
        withNull.add(null);
        expectInvalid(() -> new ProjectRecord(hafsa, projectSubmission, withNull, 18.0),
                "Null contribution entry");


        check(overview.rows() == 3 && overview.cols() == 2, "3 x 2 overview");
        check(overview.get(0, 0) == reflectionRecord && overview.get(1, 0) == null,
                "Reflection preserved; missing reflection remains null");
        check(overview.get(2, 1) == malaikaRecord, "Unmarked record is present, not missing");
        check(detail.rows() == 3 && detail.cols() == 6
                && "None".equals(detail.get(0, 1)),
                "B05 retains six questions and the real answer None");

        // ---- Added C07 checks (Malaika): guide constructor rules and reviewer cases ----
        ProjectRecord fromSetOf = new ProjectRecord(affan, projectSubmission,
                Set.of(Contribution.TESTING), 10.0);
        check(fromSetOf.getContributions().equals(EnumSet.of(Contribution.TESTING)),
                "Immutable Set.of contribution set accepted");
        ProjectRecord fullMarks = new ProjectRecord(hafsa, projectSubmission,
                EnumSet.of(Contribution.COORDINATION), 20.0);
        check(fullMarks.getPercentage() == 100.0, "Maximum marks accepted (100%)");
        check(!team.hasMember(null), "hasMember(null) returns false");

        // Team: null/blank/padded ID, null list, null student
        expectInvalid(() -> new Team(null, List.of(hafsa)), "Null team ID");
        expectInvalid(() -> new Team("  ", List.of(hafsa)), "Blank team ID");
        expectInvalid(() -> new Team(" ", List.of(hafsa)), "Unicode-whitespace team ID");
        expectInvalid(() -> new Team(" C07", List.of(hafsa)), "Padded team ID");
        expectInvalid(() -> new Team("C07", null), "Null member list");
        List<Student> withNullStudent = new ArrayList<>();
        withNullStudent.add(hafsa);
        withNullStudent.add(null);
        expectInvalid(() -> new Team("C07", withNullStudent), "Null student in team");

        // Project: title, brief link, faculty and maximum marks
        expectInvalid(() -> new Project("A3", "CS-352", "2026-Semester-II", SectionName.C,
                Purpose.BOTH, schedule, null, 20, faculty, briefLink), "Null project title");
        expectInvalid(() -> new Project("A3", "CS-352", "2026-Semester-II", SectionName.C,
                Purpose.BOTH, schedule, "  ", 20, faculty, briefLink), "Blank project title");
        expectInvalid(() -> new Project("A3", "CS-352", "2026-Semester-II", SectionName.C,
                Purpose.BOTH, schedule, " ", 20, faculty, briefLink), "Unicode-whitespace project title");
        expectInvalid(() -> new Project("A3", "CS-352", "2026-Semester-II", SectionName.C,
                Purpose.BOTH, schedule, " Team project", 20, faculty, briefLink), "Padded project title");
        expectInvalid(() -> new Project("A3", "CS-352", "2026-Semester-II", SectionName.C,
                Purpose.BOTH, schedule, "Team project", 20, faculty, null), "Null brief link");
        expectInvalid(() -> new Project("A3", "CS-352", "2026-Semester-II", SectionName.C,
                Purpose.BOTH, schedule, "Team project", 20, faculty, " "), "Unicode-whitespace brief link");
        expectInvalid(() -> new Project("A3", "CS-352", "2026-Semester-II", SectionName.C,
                Purpose.BOTH, schedule, "Team project", 20, null, briefLink), "Null assignedBy");
        expectInvalid(() -> new Project("A3", "CS-352", "2026-Semester-II", SectionName.C,
                Purpose.BOTH, schedule, "Team project", 0, faculty, briefLink), "Zero maximum marks");
        expectInvalid(() -> new Project("A3", "CS-352", "2026-Semester-II", SectionName.C,
                Purpose.BOTH, schedule, "Team project", -5, faculty, briefLink), "Negative maximum marks");
        expectInvalid(() -> new Project("A3", "CS-352", "2026-Semester-II", SectionName.C,
                Purpose.BOTH, schedule, "Team project", Double.NaN, faculty, briefLink), "NaN maximum marks");
        expectInvalid(() -> new Project("A3", "CS-352", "2026-Semester-II", SectionName.C,
                Purpose.BOTH, schedule, "Team project", Double.POSITIVE_INFINITY, faculty, briefLink),
                "Infinite maximum marks");

        // ProjectSubmission: null arguments and blank/padded link
        expectInvalid(() -> new ProjectSubmission(null, team, submissionLink, submittedAt), "Null project");
        expectInvalid(() -> new ProjectSubmission(project, null, submissionLink, submittedAt), "Null team");
        expectInvalid(() -> new ProjectSubmission(project, team, null, submittedAt), "Null submission link");
        expectInvalid(() -> new ProjectSubmission(project, team, " ", submittedAt),
                "Unicode-whitespace submission link");
        expectInvalid(() -> new ProjectSubmission(project, team, " " + submissionLink, submittedAt),
                "Padded submission link");
        expectInvalid(() -> new ProjectSubmission(project, team, submissionLink, null), "Null submission time");

        // ProjectRecord: null student/submission and infinite marks
        expectInvalid(() -> new ProjectRecord(null, projectSubmission,
                EnumSet.of(Contribution.TESTING), 10.0), "Null student");
        expectInvalid(() -> new ProjectRecord(hafsa, null,
                EnumSet.of(Contribution.TESTING), 10.0), "Null submission");
        expectInvalid(() -> new ProjectRecord(hafsa, projectSubmission,
                EnumSet.of(Contribution.COORDINATION), Double.POSITIVE_INFINITY), "Infinite marks");
        // ---- End of added C07 checks ----

        System.out.println("ALL C07 SAMPLE CHECKS PASSED");
    }
}

/*
 * C07 REQUIRED API AND VALIDATION RULES - implement these five types.
 * Put all six files in src/domain/project/; package domain.project;.
 * Reuse the merged A02, B05 and C04 code. Do not create a second Student.
 * Names/seat numbers identify the teaching team; contributions, marks, dates
 * and example.org links below are invented demonstration data only.
 * This program stores links; it does not upload, download or verify documents.
 *
 * REQUIRED API (constructors and methods are public unless stated otherwise):
 *
 * Team is final:
 *   private final String teamId;
 *   private final List<Student> members;
 *   Team(String teamId, List<Student> teamMates)
 *   String getTeamId(); List<Student> getMembers(); boolean hasMember(Student s)
 *   Require nonblank, unpadded ID and a nonempty, nonnull list with no null
 *   Student or duplicate seat number. Preserve order. Copy the list, retain
 *   the supplied immutable A02 Student references, and return an unmodifiable
 *   list. hasMember compares seat numbers; a null candidate returns false.
 *   Team does not extend Student. Membership is fixed in this snapshot.
 *
 * Project is final and extends C04 Direct:
 *   private final String title, briefLink;
 *   private final double maximumMarks;
 *   private final Faculty assignedBy;
 *   Project(String id, String courseCode, String semester, SectionName section,
 *           Purpose purpose, Schedule schedule, String title,
 *           double maximumMarks, Faculty assignedBy, String briefLink)
 *   String getName(); // returns title
 *   double getMaximumMarks(); Faculty getAssignedBy(); String getBriefLink()
 *   Pass the first six arguments to super(...); do not duplicate those fields.
 *   Require nonblank/unpadded title and briefLink, nonnull assignedBy, and a
 *   finite maximumMarks > 0. Links are supplied references, not fetched here.
 *
 * ProjectSubmission is final:
 *   private final Project project;
 *   private final Team team;
 *   private final String submissionLink;
 *   private final LocalDateTime submittedAt;
 *   ProjectSubmission(Project project, Team team, String submissionLink,
 *                     LocalDateTime submittedAt)
 *   Project getProject(); Team getTeam(); String getSubmissionLink();
 *   LocalDateTime getSubmittedAt()
 *   Require all arguments; link must be nonblank/unpadded. Every team member
 *   must have the project's SectionName. Store original references. A later
 *   submission time is retained, not automatically rejected or penalized.
 *   One submission links one team to one project; it contains no student marks.
 *
 * Contribution is a C07 enum in Contribution.java:
 *   COORDINATION, DESIGN, IMPLEMENTATION, TESTING, DOCUMENTATION
 *   These categories describe work performed; faculty evaluates its quality.
 *
 * ProjectRecord is final and extends C04 AssessmentRecord:
 *   private final ProjectSubmission submission;
 *   private final Set<Contribution> contributions;
 *   private final Double obtainedMarks;
 *   ProjectRecord(Student student, ProjectSubmission submission,
 *                 Set<Contribution> contributions, Double obtainedMarks)
 *   Project getAssessment(); // covariant override; same submission.getProject()
 *   ProjectSubmission getSubmission(); Set<Contribution> getContributions();
 *   Double getObtainedMarks(); Double getPercentage();
 *   String getEvidenceReference(); // submission.getSubmissionLink()
 *   Inherit getStudent(); pass student and submission.getProject() to super.
 *   Reject null submission/student, a nonmember student (seat match), a section
 *   mismatch, or a null/empty contribution set or null entry. Copy the set;
 *   getContributions returns an unmodifiable set. Retain enum values, not
 *   strings; duplicate categories count once. Marks may be null (unmarked);
 *   otherwise require finite 0..project.getMaximumMarks(), inclusive.
 *   getPercentage returns null for unmarked, otherwise
 *   100.0 * (obtainedMarks / getAssessment().getMaximumMarks()).
 *   A new reviewed record can replace the prior one in a NEW matrix snapshot;
 *   do not mutate the old record. No bonus/weight/grade calculation in C07.
 *
 * All invalid constructor arguments above throw IllegalArgumentException.
 * All fields are private final. No public setters or membership editing here.
 *
 * JDK 17 commands, from the repository root:
 * javac --release 17 -encoding UTF-8 -d out/C07 -sourcepath src src/domain/project/Main.java
 * java -cp out/C07 domain.project.Main
 *
 * A1 identifies Reflection; A3 identifies Project. C06 uses A2 for Midterm.
 * IDs are labels, not array positions. This demo's two column indexes are 0, 1.
 */
