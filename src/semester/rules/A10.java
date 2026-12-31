package semester.rules;

import java.util.*;

/** CS-352 / A10: Apply a feedback threshold.
 * Return INVALID if either input lies outside 0..100. Otherwise return STAR when percent meets or exceeds the supplied threshold, or NONE when it falls short. Do not assume the threshold is 80.
 * To test this file locally, double-click Check.bat. Keep the package line.
 */
public record A10(int percent, int threshold) {
    // The application calls evaluate(). Leave this method unchanged.
    public static String evaluate(int percent, int threshold) {
        return new A10(percent, threshold).decide();
    }

    // Team lead: fix the rule below. Use the inputs, not a fixed answer.
    // #decide
    private String decide() {
        // TODO: Validate both percentages and include the exact threshold.
        return percent > threshold ? "STAR" : "NONE";
    }

    // Testers: replace ? with the first answer from your card. Keep the quotes.
    // Add a second check of your own in the same method. Work out its answer by hand.

    // #case02
    private static void case02() throws Exception {
        check("?", evaluate(65,65));
        // Add your second check here: a threshold above the test score.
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
        System.out.println("A10 / four fixed checks");
        check("NONE", evaluate(79,80));
        check("STAR", evaluate(80,80));
        check("STAR", evaluate(81,80));
        check("INVALID", evaluate(101,80));
        System.out.println("case02");
        runCase("case02", A10::case02);
        System.out.printf("A10 PASS %d | FAIL %d%n",passed,failed);
        if(failed!=0) System.exit(1);
    }
}
