package collection;

import domain.Student;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

public class Register implements Iterable<Student> {
    private final HashSet<Student> students;

    public Register() {
        this.students = new HashSet<>();
    }

    public boolean add(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
        String seatNo = validateSeatNo(student.getSeatNo());

        if (findBySeatNo(seatNo) != null) {
            return false;
        }
        return students.add(student);
    }

    public Student findBySeatNo(String seatNo) {
        validateSeatNo(seatNo);

        for (Student s : students) {
            if (seatNo.equals(s.getSeatNo())) {
                return s;
            }
        }
        return null;
    }

    /**
     * Replaces the student who has the same seat number with the given student.
     *
     * @return true if a student with that seat number was found and replaced,
     *         false if there is no such student (the register is unchanged)
     */
    public boolean update(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
        String seatNo = validateSeatNo(student.getSeatNo());

        Student existing = findBySeatNo(seatNo);
        if (existing == null) {
            return false;
        }
        students.remove(existing);
        students.add(student);
        return true;
    }

    /**
     * Removes the student with the given seat number.
     *
     * @return true if a student was removed, false if the seat number was not found
     */
    public boolean removeBySeatNo(String seatNo) {
        validateSeatNo(seatNo);

        Student existing = findBySeatNo(seatNo);
        if (existing == null) {
            return false;
        }
        return students.remove(existing);
    }

    public Student[] searchByName(String query) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Name query cannot be null or blank");
        }

        String normalizedQuery = query.trim().toLowerCase(Locale.ROOT);
        List<Student> matches = new ArrayList<>();

        for (Student s : students) {
            String name = s.getName();
            if (name != null && name.toLowerCase(Locale.ROOT).contains(normalizedQuery)) {
                matches.add(s);
            }
        }

        return matches.toArray(new Student[0]);
    }

    public Student[] getAll() {
        return students.toArray(new Student[0]);
    }

    public HashSet<Student> getStudents() {
        return new HashSet<>(students);
    }

    @Override
    public Iterator<Student> iterator() {
        return new HashSet<>(students).iterator();
    }

    // Helper to enforce valid seat numbers across add and findBySeatNo
    private String validateSeatNo(String seatNo) {
        if (seatNo == null || seatNo.isBlank()) {
            throw new IllegalArgumentException("Seat number cannot be null or blank");
        }
        if (!seatNo.equals(seatNo.strip())) {
            throw new IllegalArgumentException("Seat number cannot have leading or trailing spaces");
        }
        return seatNo;
    }
}