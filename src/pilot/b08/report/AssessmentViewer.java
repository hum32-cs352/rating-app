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
        this.assessmentMatrix = assessmentMatrix;
        this.formatters = new ArrayList<>();
    }

    public void addFormatter(RecordFormatter formatter) {
        formatters.add(formatter);
    }
    public ReportTable allActivities() {

    List<String> activityIds = assessmentMatrix.getColumnIds();

    String[] headings = new String[activityIds.size() + 2];

    headings[0] = "Seat number";
    headings[1] = "Name";

    for (int c = 0; c < activityIds.size(); c++) {
        Assessment activity = assessmentMatrix.getAssessment(c);

        headings[c + 2] = activity.getId()
                + " - " + activity.getName();
    }

    String[][] rows = new String[assessmentMatrix.rows()][headings.length];

    for (int r = 0; r < assessmentMatrix.rows(); r++) {

        rows[r][0] = assessmentMatrix.getStudent(r).getSeatNo();
        rows[r][1] = assessmentMatrix.getStudent(r).getName();

        for (int c = 0; c < activityIds.size(); c++) {

            AssessmentRecord record = assessmentMatrix.get(r, c);

            if (record == null) {
                rows[r][c + 2] = "Missing";
            } else {
                rows[r][c + 2] = formatRecord(record);
            }
        }
    }

    return new ReportTable(headings, rows);
}
private String formatRecord(AssessmentRecord record) {

    for (RecordFormatter formatter : formatters) {

        if (formatter.supports(record)) {
            return formatter.format(record);
        }
    }

    return "Unsupported record";
}
public ReportTable selectedActivities(List<String> activityIds) {

    AssessmentView view = new AssessmentView(
            assessmentMatrix, activityIds);

    String[] headings = new String[view.cols() + 2];

    headings[0] = "Seat number";
    headings[1] = "Name";

    for (int c = 0; c < view.cols(); c++) {
        Assessment activity = view.getAssessment(c);

        headings[c + 2] = activity.getId()
                + " - " + activity.getName();
    }

    String[][] rows = new String[view.rows()][headings.length];

    for (int r = 0; r < view.rows(); r++) {

        rows[r][0] = view.getStudent(r).getSeatNo();
        rows[r][1] = view.getStudent(r).getName();

        for (int c = 0; c < view.cols(); c++) {

            AssessmentRecord record = view.get(r, c);

            if (record == null) {
                rows[r][c + 2] = "Missing";
            } else {
                rows[r][c + 2] = formatRecord(record);
            }
        }
    }

    return new ReportTable(headings, rows);
}  
public ReportTable reflectionAnswers(String activityId) {

    if (activityId == null) {
        throw new IllegalArgumentException("Activity ID is required");
    }

    int column = assessmentMatrix.getColumnIds().indexOf(activityId);

    if (column < 0) {
        throw new IllegalArgumentException("Unknown activity ID: " + activityId);
    }

    Assessment activity = assessmentMatrix.getAssessment(column);

    if (!(activity instanceof Reflection)) {
        throw new IllegalArgumentException(
                "Activity is not a Reflection: " + activityId);
    }

    List<String> seatNos = new ArrayList<>();
    List<StudentPortfolio> portfolios = new ArrayList<>();

    for (int r = 0; r < assessmentMatrix.rows(); r++) {

        seatNos.add(assessmentMatrix.getStudent(r).getSeatNo());

        AssessmentRecord record = assessmentMatrix.get(r, column);

        if (record instanceof ReflectionRecord) {
            ReflectionRecord reflectionRecord = (ReflectionRecord) record;
            portfolios.add(reflectionRecord.getPortfolio());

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

    List<String> questionLabels = view.getColumnIds();

    String[] headings = new String[view.cols() + 3];

    headings[0] = "Seat number";
    headings[1] = "Name";

    for (int c = 0; c < view.cols(); c++) {
        headings[c + 2] = questionLabels.get(c);
    }

    headings[headings.length - 1] = "Remarks";

    String[][] rows = new String[view.rows()][headings.length];

    for (int r = 0; r < view.rows(); r++) {

        rows[r][0] = assessmentMatrix.getStudent(r).getSeatNo();
        rows[r][1] = assessmentMatrix.getStudent(r).getName();

        for (int c = 0; c < view.cols(); c++) {
            rows[r][c + 2] = view.get(r, c);
        }

        AssessmentRecord record = assessmentMatrix.get(r, column);

        if (record instanceof ReflectionRecord) {
            StudentPortfolio portfolio =
                    ((ReflectionRecord) record).getPortfolio();

            if (portfolio.getReflection() != null) {
                rows[r][headings.length - 1] =
                        portfolio.getReflection().getRemarks();
            }
        }
    }

    return new ReportTable(headings, rows);
}
public void display(ReportTable report) {
    System.out.println(report.toText());
}

}
