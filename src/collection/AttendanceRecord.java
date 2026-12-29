

package collection;

import domain.Section;
import domain.Student;

public class AttendanceRecord {

    private Student student;
    private Course course;
    private Section section;
    private Integer[] marks;

    // Constructor
    public AttendanceRecord(Student student, Course course, Section section, int lectureCount) {

        if (student == null || course == null || section == null) {
            throw new IllegalArgumentException(
                "References cannot be null"
            );
        }

        if (!course.getCourseCode().equals(section.getCourseCode())) {
            throw new IllegalArgumentException(
                "Course and Section codes must match"
            );
        }

        // Reject a student from a different section.
        if (student.getSectionName() != section.getSectionName()) {
            throw new IllegalArgumentException(
                "Student and Section names must match"
            );
        }

        if (lectureCount <= 0) {
            throw new IllegalArgumentException(
                "Lecture count must be greater than zero"
            );
        }

        this.student = student;
        this.course = course;
        this.section = section;

        // Initially all entries are null
        this.marks = new Integer[lectureCount];
    }

    // Get student
    public Student getStudent() {
        return student;
    }

    // Get course
    public Course getCourse() {
        return course;
    }

    // Get section
    public Section getSection() {
        return section;
    }

    // Get lecture count
    public int getLectureCount() {
        return marks.length;
    }

    // Mark attendance
    public void mark(int lectureNo, int value) {

        if (lectureNo < 1 || lectureNo > marks.length) {
            throw new IllegalArgumentException(
                "Invalid lecture number"
            );
        }

        if (value != 0 && value != 1) {
            throw new IllegalArgumentException(
                "Attendance must be 0 or 1"
            );
        }

        // Store attendance (allows corrections)
        marks[lectureNo - 1] = value;
    }

    // Get attendance for a lecture
    public Integer getMark(int lectureNo) {

        if (lectureNo < 1 || lectureNo > marks.length) {
            throw new IllegalArgumentException(
                "Invalid lecture number"
            );
        }

        return marks[lectureNo - 1];
    }

    // Count present students' lectures
    public int getTotal() {

        int total = 0;

        for (Integer mark : marks) {
            if (mark != null && mark == 1) {
                total++;
            }
        }

        return total;
    }

    // Calculate percentage
    public Double getPercentage() {

        for (Integer mark : marks) {
            if (mark == null) {
                return null;
            }
        }

        return 100.0 * getTotal() / marks.length;
    }

    // Determine attendance status
    public Status getStatus() {

        Double percentage = getPercentage();

        if (percentage == null) {
            return Status.INCOMPLETE;
        }

        if (percentage < 60) {
            return Status.NOT_ELIGIBLE;
        }

        if (percentage < 75) {
            return Status.FORM_AND_FEE_REQUIRED;
        }

        return Status.ELIGIBLE;
    }

    // Nested Status enum
    public enum Status {

        INCOMPLETE,
        NOT_ELIGIBLE,
        FORM_AND_FEE_REQUIRED,
        ELIGIBLE

    }
}
