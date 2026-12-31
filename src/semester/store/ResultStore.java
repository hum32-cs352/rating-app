package semester.store;

import semester.rules.A06;
import java.io.IOException;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import static java.nio.charset.StandardCharsets.UTF_8;
import static java.nio.file.StandardCopyOption.*;

/** One small history per class and seat. One local writer only; no concurrent editing. */
public final class ResultStore {
    private final Path folder;

    public ResultStore(Path folder) {
        this.folder = Objects.requireNonNull(folder);
    }

    public Optional<Snapshot> load(String classId, String seat) throws IOException {
        List<Snapshot> history = read(classId, seat);
        return history.isEmpty() ? Optional.empty() : Optional.of(history.get(history.size() - 1));
    }

    public void save(Snapshot next) throws IOException {
        Files.createDirectories(folder);
        List<Snapshot> history = read(next.classId(), next.seat());
        if (!history.isEmpty()) {
            Snapshot previous = history.get(history.size() - 1);
            if (previous.equals(next)) return; // repeat save, no duplicate entry
            requireForward(previous, next);
        }
        history.add(next);
        StringBuilder body = new StringBuilder();
        for (Snapshot s : history) body.append(encode(s)).append('\n');
        String data = "CS352-v1 " + digest(body.toString()) + "\n" + body;
        Path target = fileFor(next.classId(), next.seat());
        Path temp = Files.createTempFile(folder, "pending-", ".tmp");
        try {
            if (!"SAVED".equals(A06.evaluate(temp, data)) || !data.equals(A06.evaluate(temp, null)))
                throw new IOException("A06 did not preserve the snapshot");
            // Fail safely if the file system cannot replace the file atomically.
            Files.move(temp, target, ATOMIC_MOVE, REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private List<Snapshot> read(String classId, String seat) throws IOException {
        Path file = fileFor(classId, seat);
        List<Snapshot> rows = new ArrayList<>();
        if (Files.notExists(file, LinkOption.NOFOLLOW_LINKS)) return rows;
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS))
            throw new IOException("Result file is not readable");
        String data = A06.evaluate(file, null);
        int split = data == null ? -1 : data.indexOf('\n');
        if (split < 0) throw new IOException("Incomplete result file");
        String body = data.substring(split + 1);
        if (!body.endsWith("\n") || !data.substring(0, split).equals("CS352-v1 " + digest(body)))
            throw new IOException("Damaged result file");
        for (String line : body.lines().toList()) {
            Snapshot s = decode(line);
            if (!classId.equals(s.classId()) || !seat.equals(s.seat()))
                throw new IOException("Result belongs to a different enrolment");
            if (!rows.isEmpty()) requireForward(rows.get(rows.size() - 1), s);
            rows.add(s);
        }
        return rows;
    }

    private static void requireForward(Snapshot old, Snapshot next) throws IOException {
        if (next.revision() == old.revision() + 1 && next.state().equals("DRAFT")) return;
        if (old.revision() != next.revision() || !Objects.equals(old.exam(), next.exam()))
            throw new IOException("Stale revision or correction without a new draft");
        boolean legal = switch (old.state()) {
            case "DRAFT" -> next.state().equals("REVIEW");
            case "REVIEW" -> next.state().equals("APPROVED");
            case "APPROVED" -> next.state().equals("RELEASED") && old.reviewer().equals(next.reviewer());
            default -> false;
        };
        if (!legal) throw new IOException("Refusing an out-of-order result update");
    }

    // Encode text fields so punctuation, tabs and Unicode never change column boundaries.
    private static String field(String text) {
        return Base64.getEncoder().encodeToString(text.getBytes(UTF_8));
    }

    private static String text(String field) {
        return new String(Base64.getDecoder().decode(field), UTF_8);
    }

    private static String encode(Snapshot s) {
        return String.join("\t", field(s.classId()), field(s.seat()), Integer.toString(s.revision()),
                s.exam() == null ? "" : s.exam().toString(), s.state(), field(s.reviewer()));
    }

    private static Snapshot decode(String line) throws IOException {
        String[] f = line.split("\t", -1);
        if (f.length != 6) throw new IOException("Invalid snapshot columns");
        try {
            return new Snapshot(text(f[0]), text(f[1]), Integer.parseInt(f[2]),
                    f[3].isEmpty() ? null : Integer.valueOf(f[3]), f[4], text(f[5]));
        } catch (IllegalArgumentException e) {
            throw new IOException("Invalid snapshot value", e);
        }
    }

    Path fileFor(String classId, String seat) {
        Snapshot.requireIdentity(classId, seat);
        return folder.resolve(digest(field(classId) + ":" + field(seat)) + ".txt");
    }

    // Stable local filename and accidental-corruption check, not access control.
    private static String digest(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
