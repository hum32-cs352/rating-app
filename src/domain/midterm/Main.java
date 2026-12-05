package domain.midterm;

import domain.Faculty;
import domain.FacultyType;
import domain.SectionName;
import domain.Student;
import pilot.c04.assessment.Purpose;
import pilot.c04.assessment.Schedule;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Locale;

/**
 * C06 sample: faculty prepares a question paper; student reads it and saves
 * answers; faculty reads the answer script and enters the obtained marks.
 * This simulates the roles. It does not implement login or automatic marking.
 * The student identity is from the existing demo; all answers/marks are invented.
 *
 * C06 IMPLEMENTS THESE THREE CLASSES FIRST (package domain.midterm):
 *
 * Mid extends C04 Direct:
 *   Mid(String id, String courseCode, String semester, SectionName section,
 *       Purpose purpose, Schedule schedule, double maximumMarks,
 *       Faculty preparedBy, File questionPaper)
 *   getName(): String -> "Midterm"
 *   getMaximumMarks(): double; getPreparedBy(): Faculty; getQuestionPaper(): File
 *   Validate nonnull references, nonblank file path, finite maximumMarks > 0.
 *   Store private final fields; reuse inherited assessment context via super(...).
 *   Do not read files in the constructor. ExamFiles performs actual disk I/O.
 *
 * MidtermRecord extends C04 AssessmentRecord:
 *   MidtermRecord(Student student, Mid mid, double obtainedMarks, File answerScript)
 *   getAssessment(): Mid; getObtainedMarks(): double; getAnswerScript(): File
 *   getPercentage(): double -> 100.0 * (obtainedMarks / mid.getMaximumMarks())
 *   getRating(): Rating; getEvidenceReference(): String -> answerScript.getPath()
 *   Inherit getStudent(); store only private final obtainedMarks and answerScript.
 *   Reject null/blank file references and nonfinite/out-of-range obtained marks.
 *   Nested enum Rating: EXCELLENT, GOOD, AVERAGE, BELOW_AVERAGE.
 *   Rating.getLabel(): "Excellent", "Good", "Average", "Below-Average".
 *   Use unrounded percentages: >=85, >=70, >=60, otherwise Below-Average.
 *
 * ExamFiles: private constructor; TWO public static methods:
 *   writeNewText(File file, String text) throws IOException
 *     Write UTF-8 using Files.writeString(file.toPath(), text, UTF_8, CREATE_NEW, WRITE).
 *     Never replace an existing file. IOException reports disk failures.
 *   readText(File file): String throws IOException
 *     Read UTF-8 using Files.readString(file.toPath(), UTF_8).
 *     Missing/unreadable files throw IOException; never return fake empty text.
 *   Both reject null/blank file paths; writeNewText rejects null text, with
 *   IllegalArgumentException. Standard Files methods close their own resources.
 *
 * RUN FROM REPOSITORY ROOT USING JDK 17:
 * javac --release 17 -encoding UTF-8 -d out/C06 -sourcepath src src/domain/midterm/Main.java
 * java -cp out/C06 domain.midterm.Main 25 18
 * java -cp out/C06 domain.midterm.Main 30 18
 * java -cp out/C06 domain.midterm.Main 20 18
 *
 * Each run creates ONE A2 exam and a separate folder under out/C06/.
 * Expected result rows: 18/25 -> 72.00% -> Good;
 * 18/30 -> 60.00% -> Average; 18/20 -> 90.00% -> Excellent.
 * File paths vary between runs. This sample precedes the A1 + A2 matrix demo.
 */
public final class Main {
    public static void main(String[] args) throws IOException {
        if (args.length > 2) {
            throw new IllegalArgumentException("Use Main [maximumMarks] [obtainedMarks]");
        }
        double maximumMarks = args.length >= 1 ? Double.parseDouble(args[0]) : 25;
        double obtainedMarks = args.length == 2 ? Double.parseDouble(args[1]) : 18;

        Faculty faculty = new Faculty("HUMERA_TARIQ", "Humera Tariq",
                "Assistant Professor", FacultyType.PERMANENT);
        Student student = new Student("B25110006008", "Affan Rauf", SectionName.C);
        Schedule schedule = new Schedule(
                LocalDateTime.of(2026, 11, 10, 9, 0),
                LocalDateTime.of(2026, 11, 10, 10, 0));

        // One new output folder per run; earlier question papers stay untouched.
        Path output = Files.createDirectories(Path.of("out", "C06"));
        File examFolder = Files.createTempDirectory(output, "exam-").toFile();
        File questionPaper = new File(examFolder, "question-paper.txt");
        File answerScript = new File(examFolder, student.getSeatNo() + "_answers.txt");
        // new File(...) specifies a path. It does not write the file's contents.

        Mid mid = new Mid("A2", "CS-352", "2026-Semester-II",
                SectionName.C, Purpose.SUMMATIVE, schedule,
                maximumMarks, faculty, questionPaper);

        // 1. Faculty prepares and writes the question paper.
        String questions = "CS-352 MIDTERM | A2 | Section C\n"
                + "Prepared by: " + faculty.getName() + "\n"
                + "Maximum marks: " + mid.getMaximumMarks() + "\n"
                + "Q1. Explain why Mid has a question-paper File.\n"
                + "Q2. Explain how MidtermRecord relates to Student and Mid.\n";
        ExamFiles.writeNewText(questionPaper, questions);
        System.out.println("Faculty prepared: " + mid.getQuestionPaper().getName());

        // 2. Student reads the SAME question paper through Mid's reference.
        String paperText = ExamFiles.readText(mid.getQuestionPaper());
        check(questions.equals(paperText), "Question-paper content preserved");
        System.out.println("Student " + student.getSeatNo() + " reads:");
        System.out.print(paperText);

        // 3. Simulate the student's written answers in a DIFFERENT file.
        String answers = "Seat: " + student.getSeatNo() + " | Assessment: A2\n"
                + "A1. Mid represents the exam; File represents its paper's path.\n"
                + "A2. A result links one Student to the shared Mid exam.\n";
        ExamFiles.writeNewText(answerScript, answers);
        System.out.println("Student submitted: " + answerScript.getName());

        // 4. Faculty reads the answer script, then enters marks (no auto-marking).
        String submittedAnswers = ExamFiles.readText(answerScript);
        check(answers.equals(submittedAnswers), "Answer-script content preserved");
        System.out.println("Faculty reads:");
        System.out.print(submittedAnswers);
        MidtermRecord result = new MidtermRecord(
                student, mid, obtainedMarks, answerScript);

        check(result.getStudent() == student, "Reuse the A02 Student");
        check(result.getAssessment() == mid, "Reuse the same Mid");
        check(mid.getPreparedBy() == faculty, "Retain the preparing faculty member");
        check(mid.getQuestionPaper().equals(questionPaper), "Question-paper reference");
        check(result.getAnswerScript().equals(answerScript), "Answer-script reference");
        check(result.getEvidenceReference().equals(answerScript.getPath()),
                "C04 evidence reference points to the answer script");
        check(Double.isFinite(result.getPercentage())
                && Math.abs(result.getPercentage() - 100.0 * (obtainedMarks / maximumMarks))
                    < 0.000001, "Percentage uses the supplied maximum");

        // Fixed expected labels for the three advertised sample runs.
        if (maximumMarks == 25 && obtainedMarks == 18)
            check("Good".equals(result.getRating().getLabel()), "18/25 is Good");
        if (maximumMarks == 30 && obtainedMarks == 18)
            check("Average".equals(result.getRating().getLabel()), "18/30 is Average");
        if (maximumMarks == 20 && obtainedMarks == 18)
            check("Excellent".equals(result.getRating().getLabel()), "18/20 is Excellent");

        System.out.printf(Locale.ROOT, "RESULT %s | %.2f/%.2f | %.2f%% | %s%n",
                student.getSeatNo(), result.getObtainedMarks(), mid.getMaximumMarks(),
                result.getPercentage(), result.getRating().getLabel());

        // 5. A second write must fail and preserve the original question paper.
        try {
            ExamFiles.writeNewText(questionPaper, "Accidental replacement");
            throw new AssertionError("FAIL: existing question paper was overwritten");
        } catch (IOException expected) {
            check(questions.equals(ExamFiles.readText(questionPaper)),
                    "Existing question paper preserved after rejected overwrite");
        }
        try {
            ExamFiles.readText(new File(examFolder, "missing.txt"));
            throw new AssertionError("FAIL: missing file was silently accepted");
        } catch (IOException expected) {
            System.out.println("[PASS] Missing file reported as IOException");
        }
        System.out.println("ALL SAMPLE CHECKS PASSED");
        System.out.println("Open the demo files in: " + examFolder.getPath());
    }

    private static void check(boolean passed, String test) {
        if (!passed) throw new AssertionError("FAIL: " + test);
        System.out.println("[PASS] " + test);
    }
}
