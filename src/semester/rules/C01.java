package semester.rules;

import java.util.*;

/** CS-352 / C01: Calculate a percentage.
 * Nonpositive max is INVALID. Otherwise null is PENDING. Points outside 0..max give INVALID. Return the nearest whole percent with a % sign. At exactly half a percent round upward. Avoid integer division.
 * To test this file locally, double-click Check.bat. Keep the package line.
 */
public record C01(Integer points, int max) {
    // The application calls evaluate(). Leave this method unchanged.
    public static String evaluate(Integer points, int max) {
        return new C01(points, max).decide();
    }

    // Team lead: fix the rule below. Use the inputs, not a fixed answer. Call rounded() from this method.
    // #decide
    private String decide() {
        // TODO: Protect the denominator and valid range. Fix premature integer division.
        if (points == null) return "PENDING";
        if (max <= 0) return "INVALID";
        return rounded(points,max) + "%";
    }

    // Helper: Round after multiplication by 100.0; half rounds up.
    // #rounded
    private static long rounded(int points, int max) {
        // TODO: fix this helper.
        return 100 * points / max;
    }

    // Testers: replace ? with the first answer from your card. Keep the quotes.
    // Add a second check of your own in the same method. Work out its answer by hand.

    // #case02
    private static void case02() throws Exception {
        check("?", evaluate(1,8));
        // Add your second check here: a score just below a rounding boundary.
    }

    // #case03
    private static void case03() throws Exception {
        check("?", evaluate(1,3));
        // Add your second check here: a fraction over one half.
    }

    // #case04
    private static void case04() throws Exception {
        check("?", evaluate(8,8));
        // Add your second check here: a new full score.
    }

    // #case05
    private static void case05() throws Exception {
        check("?", evaluate(2,1));
        // Add your second check here: an invalid maximum and a blank.
    }

    // #case06
    private static void case06() throws Exception {
        check("?", evaluate(-1,4));
        // Add your second check here: a large valid point value.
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
        System.out.println("C01 / four fixed checks");
        check("90%", evaluate(18,20));
        check("0%", evaluate(0,20));
        check("PENDING", evaluate(null,20));
        check("INVALID", evaluate(1,0));
        System.out.println("case02");
        runCase("case02", C01::case02);
        System.out.println("case03");
        runCase("case03", C01::case03);
        System.out.println("case04");
        runCase("case04", C01::case04);
        System.out.println("case05");
        runCase("case05", C01::case05);
        System.out.println("case06");
        runCase("case06", C01::case06);
        System.out.printf("C01 PASS %d | FAIL %d%n",passed,failed);
        if(failed!=0) System.exit(1);
    }
}
