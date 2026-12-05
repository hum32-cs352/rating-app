package domain.project;

import domain.Student;
import java.time.LocalDateTime;

public final class ProjectSubmission {

    private final Project project;
    private final Team team;
    private final String submissionLink;
    private final LocalDateTime submittedAt;

    public ProjectSubmission(Project project, Team team,
                             String submissionLink, LocalDateTime submittedAt) {

        if (project == null || team == null || submissionLink == null || submittedAt == null) {
            throw new IllegalArgumentException("All details are required");
        }

        if (submissionLink.isBlank() || !submissionLink.equals(submissionLink.trim())) {
            throw new IllegalArgumentException("Invalid submission link");
        }

        for (Student s : team.getMembers()) {
            if (s.getSectionName() != project.getSectionName()) {
                throw new IllegalArgumentException("Team member is from a different section");
            }
        }

        this.project = project;
        this.team = team;
        this.submissionLink = submissionLink;
        this.submittedAt = submittedAt;
    }

    public Project getProject() {
        return project;
    }

    public Team getTeam() {
        return team;
    }

    public String getSubmissionLink() {
        return submissionLink;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }
}