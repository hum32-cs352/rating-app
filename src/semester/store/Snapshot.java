package semester.store;

/** Immutable state of one enrolment. The class ID must include its term and section. */
public record Snapshot(String classId, String seat, int revision, Integer exam,
                       String state, String reviewer) {
    public Snapshot {
        requireIdentity(classId, seat);
        if (revision < 1 || exam != null && (exam < 0 || exam > 30))
            throw new IllegalArgumentException("Invalid revision or exam mark");
        if (state == null || reviewer == null)
            throw new IllegalArgumentException("State and reviewer must be supplied");
        switch (state) {
            case "DRAFT", "REVIEW" -> {
                if (!reviewer.isEmpty())
                    throw new IllegalArgumentException("Clear the previous review");
            }
            case "APPROVED", "RELEASED" -> {
                if (exam == null || reviewer.isBlank() || reviewer.equals(seat))
                    throw new IllegalArgumentException("A final mark and independent reviewer are required");
            }
            default -> throw new IllegalArgumentException("Unknown result state");
        }
    }

    static void requireIdentity(String classId, String seat) {
        if (classId == null || classId.isBlank() || seat == null || seat.isBlank())
            throw new IllegalArgumentException("Class and seat are required");
    }
}
