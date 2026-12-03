package pilot.b09.student;

import domain.SectionName;
import domain.Student;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Stores the student roster as a UTF-8 CSV file.
 *
 * <p>File format: a header row {@code seatNo,name,sectionName,enrolmentNo}, then one row per
 * student in roster order. Every record ends with CRLF. A field is quoted when it contains
 * a comma, a double quote or a line break; a quote inside a quoted field is doubled.
 * An absent enrolment number is an empty field. Enrolment numbers are always text, so
 * "000123" keeps its leading zeros.
 */
public final class CsvStudentRepository implements StudentRepository {

    // ===================== FARZAN: field and constructor =====================
    private final Path rosterFile;

    /**
     * @param rosterFile the CSV file used for saving and loading
     * @throws IllegalArgumentException if the path is null or empty
     */
    public CsvStudentRepository(Path rosterFile) {
        if (rosterFile == null || rosterFile.toString().isEmpty()) {
            throw new IllegalArgumentException("rosterFile must not be null or empty");
        }
        this.rosterFile = rosterFile;
    }

    // ===================== Shared by both operations =====================
    private static final String[] HEADER = {"seatNo", "name", "sectionName", "enrolmentNo"};

    // ===================== HASEEB: save() and private writing helpers =====================

    /**
     * Validates the complete roster first, then replaces the saved file in one step, so a
     * failed or invalid save never leaves a half-written roster behind.
     *
     * @throws IllegalArgumentException if the roster or a student in it is invalid
     * @throws IOException              if the file cannot be written
     */
    @Override
    public void save(List<Student> students) throws IOException {
        validateRoster(students);
        byte[] bytes = encodeRoster(students);
        installFile(bytes);
    }

    /** Checks the whole roster before anything is written. */
    private void validateRoster(List<Student> students) {
        if (students == null) {
            throw new IllegalArgumentException("The roster must not be null");
        }
        Set<String> seatNumbers = new HashSet<>();
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            String where = "Student " + (i + 1) + ": ";
            if (s == null) {
                throw new IllegalArgumentException(where + "is null");
            }
            if (s.getSeatNo() == null || s.getSeatNo().isBlank()) {
                throw new IllegalArgumentException(where + "seat number is empty");
            }
            if (!s.getSeatNo().equals(s.getSeatNo().strip())) {
                throw new IllegalArgumentException(where + "seat number has outer whitespace");
            }
            if (s.getName() == null || s.getName().isBlank()) {
                throw new IllegalArgumentException(where + "name is empty");
            }
            if (s.getSectionName() == null) {
                throw new IllegalArgumentException(where + "section is missing");
            }
            if (s.getEnrolmentNo() != null && (s.getEnrolmentNo().isBlank()
                    || !s.getEnrolmentNo().equals(s.getEnrolmentNo().strip()))) {
                throw new IllegalArgumentException(where
                        + "enrolment must be null or non-blank text without outer whitespace");
            }
            if (!seatNumbers.add(s.getSeatNo())) {
                throw new IllegalArgumentException(where
                        + "duplicate seat number " + s.getSeatNo());
            }
        }
    }

    /** Builds the complete UTF-8 file content in memory. */
    private byte[] encodeRoster(List<Student> students) {
        StringBuilder out = new StringBuilder(64 + students.size() * 48);
        out.append(String.join(",", HEADER)).append("\r\n");
        for (Student s : students) {
            out.append(encodeField(s.getSeatNo())).append(',')
               .append(encodeField(s.getName())).append(',')
               .append(s.getSectionName().name()).append(',')
               .append(s.getEnrolmentNo() == null ? "" : encodeField(s.getEnrolmentNo()))
               .append("\r\n");
        }
        return out.toString().getBytes(StandardCharsets.UTF_8);
    }

    /** Quotes a field when it contains a comma, quote or line break. */
    private String encodeField(String value) {
        boolean needsQuotes = value.indexOf(',') >= 0 || value.indexOf('"') >= 0
                || value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0;
        if (!needsQuotes) {
            return value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    /** Writes a temporary file beside the target, then replaces the target with it. */
    private void installFile(byte[] bytes) throws IOException {
        Path absolute = rosterFile.toAbsolutePath();
        Path folder = absolute.getParent();
        Path temp = Files.createTempFile(folder, "roster-", ".tmp");
        try {
            try (FileChannel channel = FileChannel.open(temp, StandardOpenOption.WRITE)) {
                ByteBuffer buffer = ByteBuffer.wrap(bytes);
                while (buffer.hasRemaining()) {
                    channel.write(buffer);
                }
                channel.force(true);
            }
            // Atomic replacement only; if the file system cannot do it, an IOException
            // (AtomicMoveNotSupportedException) is reported and the target stays unchanged.
            Files.move(temp, absolute, StandardCopyOption.ATOMIC_MOVE);
        } finally {
            Files.deleteIfExists(temp); // no-op after a successful move
        }
    }

    // ===================== AHMED ALI: load() and private reading helpers =====================

    /**
     * Reopens the saved roster. Every record is validated; the first problem is
     * reported as an IOException that names the file and the record.
     */
    @Override
    public List<Student> load() throws IOException {
        String text = readUtf8(rosterFile);
        List<List<String>> records = parseCsv(text);
        return toStudents(records);
    }

    /** Reads the whole file as strict UTF-8; malformed bytes are a file error. */
    private String readUtf8(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file); // NoSuchFileException is an IOException
        String text;
        try {
            text = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            throw fileError("the file is not valid UTF-8 text", e);
        }
        return (!text.isEmpty() && text.charAt(0) == '\uFEFF') ? text.substring(1) : text;
    }

    /**
     * Parses CSV text into records. Supports quoted fields containing commas,
     * doubled quotes and line breaks; accepts LF, CRLF and CR record ends.
     */
    private List<List<String>> parseCsv(String text) throws IOException {
        List<List<String>> records = new ArrayList<>();
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        boolean afterQuote = false;   // just closed a quoted field
        boolean fieldWasQuoted = false;
        boolean recordStarted = false;
        int line = 1;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < text.length() && text.charAt(i + 1) == '"') {
                        field.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                        afterQuote = true;
                    }
                } else {
                    if (c == '\n') {
                        line++;
                    }
                    field.append(c);
                }
                continue;
            }
            if (c == ',') {
                fields.add(field.toString());
                field.setLength(0);
                afterQuote = false;
                fieldWasQuoted = false;
                recordStarted = true;
            } else if (c == '\n' || c == '\r') {
                if (c == '\r' && i + 1 < text.length() && text.charAt(i + 1) == '\n') {
                    i++;
                }
                if (!recordStarted && field.length() == 0 && !fieldWasQuoted && !afterQuote) {
                    throw fileError("record " + (records.size() + 1) + ": blank line", null);
                }
                fields.add(field.toString());
                records.add(fields);
                fields = new ArrayList<>();
                field.setLength(0);
                afterQuote = false;
                fieldWasQuoted = false;
                recordStarted = false;
                line++;
            } else if (afterQuote) {
                throw fileError("record " + (records.size() + 1) + ": unexpected character after closing quote", null);
            } else if (c == '"') {
                if (field.length() != 0) {
                    throw fileError("record " + (records.size() + 1) + ": quote inside an unquoted field", null);
                }
                inQuotes = true;
                fieldWasQuoted = true;
                recordStarted = true;
            } else {
                field.append(c);
                recordStarted = true;
            }
        }
        if (inQuotes) {
            throw fileError("record " + (records.size() + 1)
                    + ": quoted field is never closed", null);
        }
        if (recordStarted || field.length() > 0 || afterQuote || !fields.isEmpty()) {
            fields.add(field.toString()); // last record without a final line break
            records.add(fields);
        }
        return records;
    }

    /** Validates the header and every record, then rebuilds Students in file order. */
    private List<Student> toStudents(List<List<String>> records) throws IOException {
        if (records.isEmpty()) {
            throw fileError("the file is empty (header row missing)", null);
        }
        if (!records.get(0).equals(List.of(HEADER))) {
            throw fileError("record 1: header must be " + String.join(",", HEADER), null);
        }
        List<Student> students = new ArrayList<>(records.size() - 1);
        Set<String> seatNumbers = new HashSet<>();
        for (int r = 1; r < records.size(); r++) {
            students.add(toStudent(records.get(r), r + 1, seatNumbers));
        }
        return students;
    }

    private Student toStudent(List<String> f, int recordNo, Set<String> seen) throws IOException {
        String where = "record " + recordNo + ": ";
        if (f.size() != HEADER.length) {
            throw fileError(where + "expected 4 fields but found " + f.size(), null);
        }
        String seatNo = f.get(0);
        String name = f.get(1);
        if (seatNo.isBlank()) {
            throw fileError(where + "seat number is empty", null);
        }
        if (!seatNo.equals(seatNo.strip())) {
            throw fileError(where + "seat number has outer whitespace", null);
        }
        if (name.isBlank()) {
            throw fileError(where + "name is empty", null);
        }
        if (!seen.add(seatNo)) {
            throw fileError(where + "duplicate seat number " + seatNo, null);
        }
        SectionName section;
        try {
            section = SectionName.valueOf(f.get(2));
        } catch (IllegalArgumentException e) {
            throw fileError(where + "section must be A, B or C but was '" + f.get(2) + "'", e);
        }
        String enrolment = f.get(3).isEmpty() ? null : f.get(3); // text: "000123" stays as is
        try {
            return enrolment == null
                    ? new Student(seatNo, name, section)
                    : new Student(seatNo, name, section, enrolment);
        } catch (IllegalArgumentException e) {
            throw fileError(where + "Student rejected the values: " + e.getMessage(), e);
        }
    }

    private IOException fileError(String detail, Throwable cause) {
        return new IOException("Invalid roster file " + rosterFile + ": " + detail, cause);
    }
}
