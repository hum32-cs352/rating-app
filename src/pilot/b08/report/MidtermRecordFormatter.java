package pilot.b08.report;

import java.math.BigDecimal;
import java.util.Locale;

import domain.midterm.MidtermRecord;
import pilot.c04.assessment.AssessmentRecord;

public final class MidtermRecordFormatter implements RecordFormatter {

    @Override
    public boolean supports(AssessmentRecord record) {
        return record instanceof MidtermRecord;
    }

    @Override
    public String format(AssessmentRecord record) {
        MidtermRecord midterm = (MidtermRecord) record;

        String obtained = formatNumber(midterm.getObtainedMarks());
        String maximum = formatNumber(
                midterm.getAssessment().getMaximumMarks());

        String percentage = String.format(
                Locale.ROOT, "%.0f", midterm.getPercentage());

        String rating = midterm.getRating().getLabel();

        return obtained + "/" + maximum
                + " · " + percentage + "%"
                + " · " + rating;
    }

    private static String formatNumber(double value) {
        return BigDecimal.valueOf(value)
                .stripTrailingZeros()
                .toPlainString();
    }
}
