package pilot.b08.report;

import java.util.ArrayList;
import java.util.List;

import domain.reflection.ReflectionMatrixView;
import domain.reflection.StudentPortfolio;
import pilot.c04.assessment.Assessment;
import pilot.c04.assessment.Reflection;
import pilot.c04.assessment.AssessmentMatrix;
import pilot.c04.assessment.AssessmentRecord;
import pilot.c04.assessment.AssessmentView;
import pilot.c04.assessment.ReflectionRecord;

public class AssessmentViewer {

    private final AssessmentMatrix assessmentMatrix;
    private final List<RecordFormatter> formatters;

    public AssessmentViewer(AssessmentMatrix assessmentMatrix) {
        if (assessmentMatrix == null) {
            throw new IllegalArgumentException(
                    "Assessment matrix cannot be null");
        }

        this.assessmentMatrix = assessmentMatrix;
        this.formatters = new ArrayList<>();
    }

    public void addFormatter(RecordFormatter formatter) {
        if (formatter == null) {
            throw new IllegalArgumentException(
                    "Formatter cannot be null");
        }

        formatters.add(formatter);
    }

    public ReportTable allActivities() {
        List<String> activityIds = assessmentMatrix.getColumnIds();

        String[] headings = new String[activityIds.size() + 2];
        headings[0] = "Seat number";
        headings[1] = "Name";

        for (int c = 0; c < activityIds.size(); c++) {
            Assessment activity = assessmentMatrix.getAssessment(c);
            headings[c + 2] = activity.getId() + " - " + activity.getName();
        }

        String[][] rows = new String[assessmentMatrix.rows()][headings.length];

        for (int r = 0; r < assessmentMatrix.rows(); r++) {
            rows[r][0] = assessmentMatrix.getStudent(r).getSeatNo();
            rows[r][1] = assessmentMatrix.getStudent(r).getName();

            for (int c = 0; c < activityIds.size(); c++) {
                AssessmentRecord record = assessmentMatrix.get(r, c);

                rows[r][c + 2] = record == null
                        ? "Missing"
                        : formatRecord(record);
            }
        }

        return new ReportTable(headings, rows);
    }

    private String formatRecord(AssessmentRecord record) {
        for (RecordFormatter formatter : formatters) {
            if (formatter.supports(record)) {
                String result = formatter.format(record);

                if (result == null || result.isBlank()) {
                    throw new IllegalStateException(
                            "Formatter returned null or blank output");
                }

                return result;
            }
        }

        return "Display format unavailable";
    }

    public ReportTable selectedActivities(List<String> activityIds) {
        if (activityIds == null) {
            throw new IllegalArgumentException(
                    "Activity selection cannot be null");
        }

        AssessmentView view = new AssessmentView(
                assessmentMatrix, activityIds);

        String[] headings = new String[view.cols() + 2];
        headings[0] = "Seat number";
        headings[1] = "Name";

        for (int c = 0; c < view.cols(); c++) {
            Assessment activity = view.getAssessment(c);
            headings[c + 2] = activity.getId() + " - " + activity.getName();
        }

        String[][] rows = new String[view.rows()][headings.length];

        for (int r = 0; r < view.rows(); r++) {
            rows[r][0] = view.getStudent(r).getSeatNo();
            rows[r][1] = view.getStudent(r).getName();

            for (int c = 0; c < view.cols(); c++) {
                AssessmentRecord record = view.get(r, c);

                rows[r][c + 2] = record == null
                        ? "Missing"
                        : formatRecord(record);
            }
        }

        return new ReportTable(headings, rows);
    }

    public ReportTable reflectionAnswers(String activityId) {
        if (activityId == null || activityId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Activity ID is required");
        }

        int column = assessmentMatrix.getColumnIds().indexOf(activityId);

        if (column < 0) {
            throw new IllegalArgumentException(
                    "Unknown activity ID: " + activityId);
        }

        Assessment activity = assessmentMatrix.getAssessment(column);

        if (!(activity instanceof Reflection)) {
            throw new IllegalArgumentException(
                    "Activity is not a Reflection: " + activityId);
        }

        List<String> seatNos = new ArrayList<>();
        List<StudentPortfolio> portfolios = new ArrayList<>();

        for (int r = 0; r < assessmentMatrix.rows(); r++) {
            String seatNo = assessmentMatrix.getStudent(r).getSeatNo();

            seatNos.add(seatNo);

            AssessmentRecord record = assessmentMatrix.get(r, column);

            if (record instanceof ReflectionRecord) {
                ReflectionRecord reflectionRecord =
                        (ReflectionRecord) record;

                StudentPortfolio portfolio =
                        reflectionRecord.getPortfolio();

                if (portfolio != null) {
                    if (!seatNo.equals(portfolio.getSeatNo())) {
                        throw new IllegalArgumentException(
                                "Portfolio seat does not match student");
                    }

                    portfolios.add(portfolio);
                }
            } else if (record != null) {
                throw new IllegalArgumentException(
                        "Invalid record for Reflection activity");
            }
        }

        ReflectionMatrixView view = new ReflectionMatrixView(
                assessmentMatrix.getCourseCode(),
                assessmentMatrix.getSemester(),
                seatNos,
                portfolios);

        if (view.cols() != 6) {
            throw new IllegalStateException(
                    "Expected six reflection questions");
        }

        List<String> questionLabels = view.getColumnIds();

        String[] headings = new String[view.cols() + 2];
        headings[0] = "Seat number";
        headings[1] = "Name";

        for (int c = 0; c < view.cols(); c++) {
            headings[c + 2] = questionLabels.get(c);
        }

        String[][] rows = new String[view.rows()][headings.length];

        for (int r = 0; r < view.rows(); r++) {
            rows[r][0] = assessmentMatrix.getStudent(r).getSeatNo();
            rows[r][1] = assessmentMatrix.getStudent(r).getName();

            for (int c = 0; c < view.cols(); c++) {
                rows[r][c + 2] = view.get(r, c);
            }
        }

        return new ReportTable(headings, rows);
    }

    public void display(ReportTable report) {
        if (report == null) {
            throw new IllegalArgumentException(
                    "Report cannot be null");
        }

        // toText() already ends with a line separator.
        System.out.print(report.toText());
    }
}