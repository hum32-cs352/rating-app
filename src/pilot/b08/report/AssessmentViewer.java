package pilot.b08.report;

import java.util.ArrayList;
import java.util.List;

import domain.reflection.ReflectionQuestion;
import domain.reflection.SelfReflection;
import pilot.c04.assessment.AssessmentMatrix;
import pilot.c04.assessment.AssessmentRecord;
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
    headings[1] =  "Name";

    for (int c = 0; c < activityIds.size(); c++) {
        headings[c + 2] = activityIds.get(c);
    }

    String[][] rows = new String[assessmentMatrix.rows()][headings.length];

    for (int r = 0; r < assessmentMatrix.rows(); r++) {

        rows[r][0] = 
        assessmentMatrix.getStudent(r).getSeatNo();
        rows[r][1] = 
        assessmentMatrix.getStudent(r).getName(); 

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

    if (activityIds == null) {
        throw new IllegalArgumentException("Activity IDs are required");
    }

    

    String[] headings = new String[activityIds.size() + 2];
    headings[0] = "Seat number";
    headings[1] = "Name";

    for (int c = 0; c < activityIds.size(); c++) {

        if (!assessmentMatrix.getColumnIds().contains(activityIds.get(c))) {
            throw new IllegalArgumentException("Unknown activity ID: " + activityIds.get(c));
        }

        headings[c + 2] = activityIds.get(c);
    }

    String[][] rows = new String[assessmentMatrix.rows()][headings.length];

    for (int r = 0; r < assessmentMatrix.rows(); r++) {

        rows[r][0] = 
        assessmentMatrix.getStudent(r).getSeatNo();
        rows[r][1] = 
        assessmentMatrix.getStudent(r).getName();

        for (int c = 0; c < activityIds.size(); c++) {

            int matrixColumn = assessmentMatrix.getColumnIds()
                    .indexOf(activityIds.get(c));

            AssessmentRecord record = assessmentMatrix.get(r, matrixColumn);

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

    if (!assessmentMatrix.getColumnIds().contains(activityId)) {
        throw new IllegalArgumentException("Unknown activity ID: " + activityId);
    }

    int column = assessmentMatrix.getColumnIds().indexOf(activityId);

    ReflectionQuestion[] questions = ReflectionQuestion.values();

    String[] headings = new String[questions.length + 3];
    headings[0] = "Seat number";
    headings[1] = "Name";

    for (int i = 0; i < questions.length; i++) {
        headings[i + 2] = questions[i].getLabel();
    }

    headings[headings.length - 1] = "Remarks";

    String[][] rows = new String[assessmentMatrix.rows()][headings.length];

    for (int r = 0; r < assessmentMatrix.rows(); r++) {

        rows[r][0] = 
        assessmentMatrix.getStudent(r).getSeatNo();
        rows[r][1] = 
        assessmentMatrix.getStudent(r).getName();

        AssessmentRecord record = assessmentMatrix.get(r, column);

        if (record instanceof ReflectionRecord) {

            ReflectionRecord reflectionRecord = (ReflectionRecord) record;

            SelfReflection reflection =
                    reflectionRecord.getPortfolio().getReflection();

            for (int i = 0; i < questions.length; i++) {
                rows[r][i + 2] = reflection.getAnswer(questions[i]);
            }

            rows[r][headings.length - 1] = reflection.getRemarks();

        } else {
            for (int i = 2; i < headings.length; i++) {
                rows[r][i] = "Missing";
            }
        }
    }

    return new ReportTable(headings, rows);
}
public void display(ReportTable report) {
    System.out.println(report.toText());
}

}
