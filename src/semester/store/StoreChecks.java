package semester.store;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

/** Run against synthetic records only. The test creates and removes its own folder. */
public final class StoreChecks {
    private static int passed;

    private interface Action { void run() throws IOException; }

    private static void check(String label, boolean success) {
        if (!success) throw new AssertionError(label);
        passed++;
        System.out.println("PASS " + label);
    }

    private static void rejected(String label, Action action) {
        try {
            action.run();
            throw new AssertionError("Expected rejection: " + label);
        } catch (IOException | IllegalArgumentException expected) {
            check(label, true);
        }
    }

    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("semester-store-");
        passed = 0;
        try {
            ResultStore store = new ResultStore(dir);
            String a = "CS-352/2026-27/1/2/B";
            String b = "CS-352/2026-27/1/2/LAB-7";
            String seat = "S01";
            check("missing result", store.load(a, seat).isEmpty());
            Snapshot draft = new Snapshot(a, seat, 1, 24, "DRAFT", "");
            store.save(draft);
            store.save(draft);
            Path file = store.fileFor(a, seat);
            check("repeat save creates no duplicate", Files.readAllLines(file).size() == 2);
            rejected("no shortcut to release", () ->
                store.save(new Snapshot(a, seat, 1, 24, "RELEASED", "T01")));
            store.save(new Snapshot(a, seat, 1, 24, "REVIEW", ""));
            rejected("author cannot approve", () -> new Snapshot(a, seat, 1, 24, "APPROVED", seat));
            store.save(new Snapshot(a, seat, 1, 24, "APPROVED", "T-Ω"));
            Snapshot released = new Snapshot(a, seat, 1, 24, "RELEASED", "T-Ω");
            store.save(released);
            check("release survives reopen", new ResultStore(dir).load(a, seat).orElseThrow().equals(released));
            Snapshot pending = new Snapshot(b, seat, 1, null, "DRAFT", "");
            store.save(pending);
            check("same seat, separate classes", store.load(a, seat).orElseThrow().equals(released)
                    && store.load(b, seat).orElseThrow().equals(pending));
            rejected("no in-place correction", () ->
                store.save(new Snapshot(a, seat, 1, 27, "DRAFT", "")));
            Snapshot edit = new Snapshot(a, seat, 2, 27, "DRAFT", "");
            store.save(edit);
            check("correction reopens as draft", new ResultStore(dir).load(a, seat).orElseThrow().equals(edit));
            check("history retains earlier release", Files.readString(file).contains("RELEASED"));
            rejected("stale writer blocked", () -> store.save(released));
            check("new revision intact", store.load(a, seat).orElseThrow().equals(edit));
            rejected("unknown state", () -> new Snapshot(a, seat, 1, 24, "LIVE", "T01"));
            Files.writeString(file, Files.readString(store.fileFor(b, seat)));
            rejected("wrong enrolment blocked", () -> store.load(a, seat));
            Files.writeString(file, "MISSING");
            rejected("damaged file is not an absent file", () -> store.load(a, seat));
            rejected("no overwrite after corruption", () -> store.save(edit));
            check("damaged contents retained", Files.readString(file).equals("MISSING"));
            System.out.println("STORE PASS " + passed + " | FAIL 0");
        } finally {
            try (var paths = Files.walk(dir)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(path);
            }
        }
    }
}
