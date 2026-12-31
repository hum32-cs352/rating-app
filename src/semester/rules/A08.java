package semester.rules;

import java.util.*;

/** CS-352 / A08: Record class participation.
 * Absence with no mark gives ABSENT. A mark recorded during absence is INVALID, even zero. Present with no mark gives PENDING. Otherwise return the mark as digits if it is within 0..20, inclusive, or INVALID.
 * To test this file locally, double-click Check.bat. Keep the package line.
 */
public record A08(boolean present, Integer mark) {
    // The application calls evaluate(). Leave this method unchanged.
    public static String evaluate(boolean present, Integer mark) {
        return new A08(present, mark).decide();
    }

    // Team lead: fix the rule below. Use the inputs, not a fixed answer. Call inRange() from this method.
    // #decide
    private String decide() {
        // TODO: Reject absent students with a recorded mark. A recorded zero is valid.
        if (!present) return "ABSENT";
        if (mark == null) return "PENDING";
        return inRange(mark) ? mark.toString() : "INVALID";
    }

    // Helper: Check that the mark is in 0..20 inclusive.
    // #inRange
    private static boolean inRange(int mark) {
        // TODO: fix this helper.
        return mark > 0 && mark <= 20;
    }

    // Testers: replace ? with the first answer from your card. Keep the quotes.
    // Add a second check of your own in the same method. Work out its answer by hand.

    // #case02
    private static void case02() throws Exception {
        check("?", evaluate(true,20));
        // Add your second check here: one point above the limit.
    }

    // #case03
    private static void case03() throws Exception {
        check("?", evaluate(false,0));
        // Add your second check here: a mark just below the participation cap.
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
        System.out.println("A08 / four fixed checks");
        check("ABSENT", evaluate(false,null));
        check("0", evaluate(true,0));
        check("PENDING", evaluate(true,null));
        check("INVALID", evaluate(false,5));
        System.out.println("case02");
        runCase("case02", A08::case02);
        System.out.println("case03");
        runCase("case03", A08::case03);
        System.out.printf("A08 PASS %d | FAIL %d%n",passed,failed);
        if(failed!=0) System.exit(1);
    }
}
