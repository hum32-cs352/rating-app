package semester.rules;

import java.util.*;

/** CS-352 / C10: Audit a displayed percentage.
 * For max below 1 or points outside 0..max return INVALID. Otherwise recompute the whole percent, rounding half upward. Return MATCH for an exact display, else FIX:n% with the corrected percentage. An incorrect shown value is repairable.
 * To test this file locally, double-click Check.bat. Keep the package line.
 */
public record C10(int points, int max, int shown) {
    // The application calls evaluate(). Leave this method unchanged.
    public static String evaluate(int points, int max, int shown) {
        return new C10(points, max, shown).decide();
    }

    // Team lead: fix the rule below. Use the inputs, not a fixed answer. Call percent() from this method.
    // #decide
    private String decide() {
        // TODO: Reject impossible scores. Avoid both overflow and truncated percentages.
        if (max < 1) return "INVALID";
        long value = percent(points, max);
        return shown == value ? "MATCH" : "FIX:" + value + "%";
    }

    // Helper: Use long integer arithmetic to avoid early truncation and overflow.
    // #percent
    private static long percent(int points, int max) {
        // TODO: fix this helper.
        return 100 * points / max;
    }

    // Testers: replace ? with the first answer from your card. Keep the quotes.
    // Add a second check of your own in the same method. Work out its answer by hand.

    // #case02
    private static void case02() throws Exception {
        check("?", evaluate(1,8,12));
        // Add your second check here: a display one point above the rounded value.
    }

    // #case03
    private static void case03() throws Exception {
        check("?", evaluate(1,3,33));
        // Add your second check here: an incorrect value for zero points.
    }

    // #case04
    private static void case04() throws Exception {
        check("?", evaluate(11,10,110));
        // Add your second check here: a negative maximum.
    }

    // #case05
    private static void case05() throws Exception {
        check("?", evaluate(10,10,101));
        // Add your second check here: a valid large input where 100 × points overflows int.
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
        System.out.println("C10 / four fixed checks");
        check("MATCH", evaluate(18,20,90));
        check("FIX:90%", evaluate(18,20,85));
        check("INVALID", evaluate(0,0,0));
        check("MATCH", evaluate(0,10,0));
        System.out.println("case02");
        runCase("case02", C10::case02);
        System.out.println("case03");
        runCase("case03", C10::case03);
        System.out.println("case04");
        runCase("case04", C10::case04);
        System.out.println("case05");
        runCase("case05", C10::case05);
        System.out.printf("C10 PASS %d | FAIL %d%n",passed,failed);
        if(failed!=0) System.exit(1);
    }
}
