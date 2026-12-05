package domain.midterm;

import domain.Student;
import pilot.c04.assessment.AssessmentRecord;
import java.io.File;

public final class MidtermRecord extends AssessmentRecord {

    public enum Rating {
        EXCELLENT("Excellent"),
        GOOD("Good"),
        AVERAGE("Average"),
        BELOW_AVERAGE("Below-Average");

        private final String label;

        Rating(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private final double obtainedMarks;
    private final File answerScript;

    public MidtermRecord(Student student, Mid mid, double obtainedMarks, File answerScript) {
        super(student, mid);
        if (answerScript == null || answerScript.getPath().trim().isEmpty()) {
            throw new IllegalArgumentException("answerScript is required");
        }
        if (!Double.isFinite(obtainedMarks) || obtainedMarks < 0 || obtainedMarks > mid.getMaximumMarks()) {
            throw new IllegalArgumentException("obtainedMarks must be between 0 and maximumMarks");
        }
        this.obtainedMarks = obtainedMarks;
        this.answerScript = answerScript;
    }

    @Override
    public Mid getAssessment() {
        return (Mid) super.getAssessment();
    }

    public double getObtainedMarks() {
        return obtainedMarks;
    }

    public File getAnswerScript() {
        return answerScript;
    }

    public double getPercentage() {
        return 100.0 * (obtainedMarks / getAssessment().getMaximumMarks());
    }

    public Rating getRating() {
        double pct = getPercentage();
        if (pct >= 85.0) return Rating.EXCELLENT;
        if (pct >= 70.0) return Rating.GOOD;
        if (pct >= 60.0) return Rating.AVERAGE;
        return Rating.BELOW_AVERAGE;
    }

    @Override
    public String getEvidenceReference() {
        return answerScript.getPath();
    }
}