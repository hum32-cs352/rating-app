package semester.rules;

import java.util.*;
import java.nio.file.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** CS-352 / A06: Reopen the same evidence.
 * Use Files and UTF-8. Nonblank payload: write the entire text, replacing the old file; return SAVED. Null payload: read back exact text or return MISSING if absent. Blank text or null path: INVALID, no change. Propagate other I/O failures. Tests use temporary paths.
 * To test this file locally, double-click Check.bat. Keep the package line.
 */
public record A06(Path path, String payload) {
    // The application calls evaluate(). Leave this method unchanged.
    public static String evaluate(Path path, String payload) throws IOException {
        return new A06(path, payload).decide();
    }

    // Team lead: fix the rule below. Use the inputs, not a fixed answer. Call badText() from this method.
    // #decide
    private String decide() throws IOException {
        // TODO: Preserve saved bytes on invalid writes. Check null paths and blank text.
        if (payload == null) return Files.exists(path) ? Files.readString(path) : "MISSING";
        if (badText(payload)) return "INVALID";
        Files.writeString(path, payload);
        return "SAVED";
    }

    // Helper: Reject blank text. Null requests a read, not an invalid write.
    // #badText
    private static boolean badText(String payload) {
        // TODO: fix this helper.
        return payload.isEmpty();
    }

    private static Path p,q,custom;

    // Testers: replace ? with the first answer from your card. Keep the quotes.
    // Add a second check of your own in the same method. Work out its answer by hand.

    // #case02
    private static void case02() throws Exception {
        check("?", evaluate(p,"P2:E08"));
        // Add your second check here: save a value containing a comma. Use custom for your second file.
    }

    // #case03
    private static void case03() throws Exception {
        Files.writeString(p, "P2:E08");
        check("?", evaluate(p,null));
        // Add your second check here: read a missing file. Use custom for your second file.
    }

    // #case04
    private static void case04() throws Exception {
        Files.writeString(p, "P2:E08");
        check("?", evaluate(p,""));
        // Add your second check here: write whitespace only. Use custom for your second file.
    }

    // #case05
    private static void case05() throws Exception {
        Files.writeString(p, "P2:E08");
        evaluate(p, "");
        check("?", evaluate(p,null));
        // Add your second check here: write "007" to custom first, then check that it reads back as "007". Use custom for your second file.
    }

    // #case06
    private static void case06() throws Exception {
        check("?", evaluate(q,"007:Ω"));
        // Add your second check here: save leading spaces. Use custom for your second file.
    }

    // #case07
    private static void case07() throws Exception {
        Files.writeString(q, "007:Ω");
        check("?", evaluate(q,null));
        // Add your second check here: save text with an internal line break. Use custom for your second file.
    }

    // #case08
    private static void case08() throws Exception {
        check("?", evaluate(null,"x"));
        // Add your second check here: write non-Latin text. Use custom for your second file.
    }

    // Supplied code below. Do not change this section.
    private static int passed, failed;
    private interface Case { void run() throws Exception; }
    private static void runCase(String label, Case task) {
        int before = passed + failed;
        try { task.run(); }
        catch (Exception e) {
            failed++;
            System.out.println("FAIL " + label + ": " + e);
            return;
        }
        if (passed + failed - before < 2) {
            failed++;
            System.out.println("FAIL " + label + ": add the second check.");
        }
    }
    private static void check(String expected,String actual) {
        boolean ok=Objects.equals(expected,actual);
        if(ok) passed++; else failed++;
        System.out.printf("%s expected=[%s] actual=[%s]%n",ok?"PASS":"FAIL",expected,actual);
    }

    public static void main(String[] args) throws Exception {
        Path temp=Files.createTempDirectory("cs352-evidence-");
        p=temp.resolve("p.txt"); q=temp.resolve("q.txt"); custom=temp.resolve("custom.txt");
        try {
            System.out.println("A06 / four fixed checks");
            check("SAVED", evaluate(p,"P1:E07"));
            check("P1:E07", evaluate(p,null));
            check("INVALID", evaluate(p,"  "));
            check("MISSING", evaluate(q,null));
            System.out.println("case02");
            Files.deleteIfExists(custom);
            runCase("case02", A06::case02);
            System.out.println("case03");
            Files.deleteIfExists(custom);
            runCase("case03", A06::case03);
            System.out.println("case04");
            Files.deleteIfExists(custom);
            runCase("case04", A06::case04);
            System.out.println("case05");
            Files.deleteIfExists(custom);
            runCase("case05", A06::case05);
            System.out.println("case06");
            Files.deleteIfExists(custom);
            runCase("case06", A06::case06);
            System.out.println("case07");
            Files.deleteIfExists(custom);
            runCase("case07", A06::case07);
            System.out.println("case08");
            Files.deleteIfExists(custom);
            runCase("case08", A06::case08);
        } finally {
            Files.deleteIfExists(p); Files.deleteIfExists(q); Files.deleteIfExists(custom); Files.deleteIfExists(temp);
        }
        System.out.printf("A06 PASS %d | FAIL %d%n",passed,failed);
        if(failed!=0) System.exit(1);
    }
}
