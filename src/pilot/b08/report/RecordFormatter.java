package pilot.b08.report;

import pilot.c04.assessment.AssessmentRecord;

/** Supplied extension point: each formatter describes one supported kind of record. */
public interface RecordFormatter {
    boolean supports(AssessmentRecord record);
    String format(AssessmentRecord record);


    
}
