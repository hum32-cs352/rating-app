package collection;

public final class Course {
    private final String courseCode;
    private final String title;
    private final String outlineFile;

    public Course(String courseCode, String title, String outlineFile) {
        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("courseCode cannot be null or blank");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title cannot be null or blank");
        }
        if (outlineFile == null || outlineFile.isBlank()) {
            throw new IllegalArgumentException("outlineFile cannot be null or blank");
        }

        this.courseCode = courseCode;
        this.title = title;
        this.outlineFile = outlineFile;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getTitle() {
        return title;
    }

    public String getOutlineFile() {
        return outlineFile;
    }
}