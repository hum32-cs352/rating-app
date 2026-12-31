package semester.rules;

import java.util.*;

/** CS-352 / B07: Correct a mark safely.
 * If max is not positive or old is outside 0..max, return INVALID. A missing, negative or oversized edit leaves old unchanged. Otherwise accept the edit. Return the retained or corrected mark as digits.
 * To test this file locally, double-click Check.bat. Keep the package line.
 */
public record B07(int old, Integer edit, int max) {
    // The application calls evaluate(). Leave this method unchanged.
    public static String evaluate(int old, Integer edit, int max) {
        return new B07(old, edit, max).decide();
    }

    // Team lead: fix the rule below. Use the inputs, not a fixed answer. Call valid() from this method.
    // #decide
    private String decide() {
        // TODO: Check the original score and maximum. Invalid edits must keep the previous value.
        if (edit == null || !valid(edit,max)) return String.valueOf(old);
        return edit.toString();
    }

    // Helper: Accept zero and max as valid marks.
    // #valid
    private static boolean valid(int n, int max) {
        // TODO: fix this helper.
        return n > 0 && n <= max;
    }

    // Testers: replace ? with the first answer from your card. Keep the quotes.
    // Add a second check of your own in the same method. Work out its answer by hand.

    // #case02
    private static void case02() throws Exception {
        check("?", evaluate(0,-1,10));
        // Add your second check here: a smaller but valid edit.
    }

    // #case03
    private static void case03() throws Exception {
        check("?", evaluate(11,9,10));
        // Add your second check here: a negative maximum.
    }

    // #case04
    private static void case04() throws Exception {
        check("?", evaluate(24,27,30));
        // Add your second check here: an edit above the exam cap.
    }

    // #case05
    private static void case05() throws Exception {
        check("?", evaluate(0,0,0));
        // Add your second check here: an unchanged valid mark.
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
        System.out.println("B07 / four fixed checks");
        check("10", evaluate(8,10,10));
        check("8", evaluate(8,11,10));
        check("8", evaluate(8,null,10));
        check("0", evaluate(8,0,10));
        System.out.println("case02");
        runCase("case02", B07::case02);
        System.out.println("case03");
        runCase("case03", B07::case03);
        System.out.println("case04");
        runCase("case04", B07::case04);
        System.out.println("case05");
        runCase("case05", B07::case05);
        System.out.printf("B07 PASS %d | FAIL %d%n",passed,failed);
        if(failed!=0) System.exit(1);
    }
}
