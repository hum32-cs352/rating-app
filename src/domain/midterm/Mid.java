package domain.midterm;

import java.io.File;

import domain.Faculty;
import domain.SectionName;
import pilot.c04.assessment.Direct;
import pilot.c04.assessment.Purpose;
import pilot.c04.assessment.Schedule;

/**
 * Mid = one shared midterm exam (A2).
 * Extends C04's abstract Direct.
 * Stores maximum marks, the Faculty who prepared it,
 * and the question-paper File.
 * Author: Izza Sohail (Coordinator)
 */
public final class Mid extends Direct {

    private final double maximumMarks;
    private final Faculty preparedBy;
    private final File questionPaper;

    public Mid(String id, String courseCode, String term,
               SectionName section, Purpose purpose, Schedule schedule,
               double maximumMarks, Faculty faculty, File questionPaper) {

        super(id, courseCode, term, section, purpose, schedule);

        if (Double.isNaN(maximumMarks)
                || Double.isInfinite(maximumMarks)
                || maximumMarks <= 0) {
            throw new IllegalArgumentException(
                    "maximumMarks must be finite and > 0");
        }

        if (faculty == null) {
            throw new IllegalArgumentException("faculty must not be null");
        }

        if (questionPaper == null || questionPaper.getPath().isBlank()) {
            throw new IllegalArgumentException(
                    "questionPaper must not be null or blank");
        }

        this.maximumMarks = maximumMarks;
        this.preparedBy = faculty;
        this.questionPaper = questionPaper;
    }

    /**
     * The A2 column is shown as "A2 Midterm".
     */
    @Override
    public String getName() {
        return "Midterm";
    }

    public double getMaximumMarks() {
        return maximumMarks;
    }

    public Faculty getPreparedBy() {
        return preparedBy;
    }

    public File getQuestionPaper() {
        return questionPaper;
    }
}