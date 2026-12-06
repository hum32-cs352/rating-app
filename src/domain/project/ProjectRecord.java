package domain.project;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

import domain.Student;

import pilot.c04.assessment.AssessmentRecord;

public final class ProjectRecord extends AssessmentRecord {

    private final ProjectSubmission submission;
    private final Set<Contribution> contributions;
    private final Double obtainedMarks;

    public ProjectRecord(Student student, ProjectSubmission submission,Set<Contribution> contributions, Double obtainedMarks) {
        super(student, submission == null ? null : submission.getProject());

        if (student == null || submission == null) {
            throw new IllegalArgumentException("Student and submission are required");
        }
        Project project = submission.getProject();


        if (!submission.getTeam().hasMember(student)) {
        throw new IllegalArgumentException("Student is not a team member");
        }
                

        if (contributions == null || contributions.isEmpty()) {
            throw new IllegalArgumentException("Invalid contributions");
        }
        for (Contribution c : contributions) {
            if (c == null) {
                throw new IllegalArgumentException("Invalid contributions");
            }
        }


        if(obtainedMarks!=null){
            Double o=obtainedMarks;
            if (o.isNaN()||o.isInfinite()||o<0||o>project.getMaximumMarks()){
                throw new IllegalArgumentException("Marks out of range");
            }
        }
        

        this.submission = submission;
        this.contributions = Collections.unmodifiableSet(EnumSet.copyOf(contributions));
        this.obtainedMarks = obtainedMarks;
    }



    @Override
    public Project getAssessment() {
         return submission.getProject(); 
        }

    public ProjectSubmission getSubmission() { 
        return submission;
    }

    public Set<Contribution> getContributions() { 
        return contributions; 

    }

    public Double getObtainedMarks() { 
        return obtainedMarks; 

    }

    public Double getPercentage() {
        if (obtainedMarks == null) {
            return null;
        }
        return 100.0 * (obtainedMarks / getAssessment().getMaximumMarks());
    }

    @Override
    public String getEvidenceReference() { 
        return submission.getSubmissionLink(); 
        }
    }


