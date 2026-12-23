package pilot.b08.report;

import java.math.BigDecimal;
import java.util.Locale;

import domain.project.ProjectRecord;
import pilot.c04.assessment.AssessmentRecord;

public final class ProjectRecordFormatter implements RecordFormatter {

    @Override
    public boolean supports(AssessmentRecord record) {
        return record instanceof ProjectRecord;
    }

    @Override
    public String format(AssessmentRecord record) {
        ProjectRecord project = (ProjectRecord) record;

        if (project.getObtainedMarks() == null) {
            return "Pending marking";
        }

        String obtained = formatNumber(project.getObtainedMarks());
        String maximum = formatNumber(
                project.getAssessment().getMaximumMarks());

        String percentage = String.format(
                Locale.ROOT, "%.0f", project.getPercentage());

        return obtained + "/" + maximum + " · " + percentage + "%";
    }

    private static String formatNumber(double value) {
        return BigDecimal.valueOf(value)
                .stripTrailingZeros()
                .toPlainString();
    }
}
