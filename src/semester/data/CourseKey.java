package semester.data;

/** A seat number is only unique together with this key. The alias is not the key. */
public record CourseKey(String course, String academicYear, int studyYear,
                        int semester, String section) {
    public CourseKey {
        if (bad(course) || bad(academicYear) || bad(section) || studyYear < 1 || semester < 1) {
            throw new IllegalArgumentException("Incomplete course key");
        }
    }

    private static boolean bad(String value) {
        return value == null || value.isBlank() || !value.equals(value.strip());
    }
}
