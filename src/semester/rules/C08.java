package semester.rules;

import java.util.*;

/** CS-352 / C08: Record a midterm outcome.
 * Absence with no mark gives ABSENT. A mark recorded during absence is INVALID, even zero. Present with no mark gives PENDING. Otherwise return the mark as digits if it is within 0..25, inclusive, or INVALID.
 * To test this file locally, double-click Check.bat. Keep the package line.
 */
public record C08(boolean present, Integer mark) {
    // The application calls evaluate(). Leave this method unchanged.
    public static String evaluate(boolean present, Integer mark) {
        return new C08(present, mark).decide();
    }

    // Team lead: fix the rule below. Use the inputs, not a fixed answer. Call inRange() from this method.
    // #decide
    private String decide() {
        // TODO: Keep absence, a pending mark and zero separate. Reject invalid scores.
        if (!present) return "ABSENT";
        if (mark == null) return "PENDING";
        return inRange(mark) ? mark.toString() : "INVALID";
    }

    // Helper: Check that the mark is in 0..25 inclusive.
    // #inRange
    private static boolean inRange(int mark) {
        // TODO: fix this helper.
        return mark <= 25;
    }

    // Testers: replace ? with the first answer from your card. Keep the quotes.
    // Add a second check of your own in the same method. Work out its answer by hand.

    // #case02
    private static void case02() throws Exception {
        check("?", evaluate(true,25));
        // Add your second check here: a mark above 25.
    }

    // #case03
    private static void case03() throws Exception {
        check("?", evaluate(false,0));
        // Add your second check here: a present student with a small positive mark.
    }

    // #case04
    private static void case04() throws Exception {
        check("?", evaluate(true,26));
        // Add your second check here: an absent student with a negative mark.
    }

    // #case05
    private static void case05() throws Exception {
        check("?", evaluate(true,-1));
        // Add your second check here: a present student just below the limit.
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
        System.out.println("C08 / four fixed checks");
        check("ABSENT", evaluate(false,null));
        check("0", evaluate(true,0));
        check("PENDING", evaluate(true,null));
        check("INVALID", evaluate(false,5));
        System.out.println("case02");
        runCase("case02", C08::case02);
        System.out.println("case03");
        runCase("case03", C08::case03);
        System.out.println("case04");
        runCase("case04", C08::case04);
        System.out.println("case05");
        runCase("case05", C08::case05);
        System.out.printf("C08 PASS %d | FAIL %d%n",passed,failed);
        if(failed!=0) System.exit(1);
    }
}
