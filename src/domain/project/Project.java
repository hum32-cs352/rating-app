package domain.project;

import domain.Faculty;
import domain.SectionName;
import pilot.c04.assessment.Direct;
import pilot.c04.assessment.Purpose;
import pilot.c04.assessment.Schedule;

public final class Project extends Direct{

    private final String title;
    private final String brieflink;
    private final double maximumMarks;
    private final Faculty assignedBy;   

public Project(String id, String courseCode, String semester,SectionName sectionName, Purpose purpose,
             Schedule schedule, String title, double maximumMarks,Faculty assignedBy, String briefLink) {
        super(id, courseCode, semester, sectionName, purpose, schedule);
        

        if (title == null || title.trim().isEmpty() || !title.equals(title.trim())) throw new IllegalArgumentException("Title is required");
        if (briefLink == null || briefLink.trim().isEmpty() || !briefLink.equals(briefLink.trim())) throw new IllegalArgumentException("briefLink is required");
        if (assignedBy == null) throw new IllegalArgumentException("assignedBy is required");
        if (Double.isNaN(maximumMarks)||Double.isInfinite(maximumMarks)||maximumMarks<=0) throw new IllegalArgumentException();


            this.title=title;
            this.brieflink=briefLink;
            this.maximumMarks=maximumMarks;
            this.assignedBy=assignedBy;        
    }
    
    
    public String getName(){
         return title; 
    }

    public String getBriefLink(){
        return brieflink;
    }

    public double getMaximumMarks() {
        return maximumMarks;
    }

    public Faculty getAssignedBy(){
        return assignedBy;
    }



}
