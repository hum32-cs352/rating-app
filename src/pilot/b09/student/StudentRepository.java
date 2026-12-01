package pilot.b09.student;

import domain.Student;
import java.io.IOException;
import java.util.List;

/**
 * Saves and reopens the department office's student roster.
 * Implementations must preserve the number of students, their order and all four
 * fields: seat number, name, section and optional enrolment number (null if absent).
 */
public interface StudentRepository {

    /**
     * Saves the whole roster, replacing any earlier saved roster.
     *
     * @param students the complete roster, in the order to be preserved
     * @throws IOException if the roster cannot be written
     */
    void save(List<Student> students) throws IOException;

    /**
     * Reopens the saved roster in its saved order.
     *
     * @return a new list holding the restored students
     * @throws IOException if the file is missing, unreadable or invalid
     */
    List<Student> load() throws IOException;
}
