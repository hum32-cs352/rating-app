package semester.rules;

import java.util.*;

/** CS-352 / A04: Check one criterion.
 * Reject a nonpositive maximum first. For a positive maximum, null means PENDING. Accept both endpoints 0 and max. Return VALID for an in-range mark and INVALID for every other case.
 * To test this file locally, double-click Check.bat. Keep the package line.
 */
public record A04(Integer score, int max) {
    // The application calls evaluate(). Leave this method unchanged.
    public static String evaluate(Integer score, int max) {
        return new A04(score, max).decide();
    }

    // Team lead: fix the rule below. Use the inputs, not a fixed answer. Call inside() from this method.
    // #decide
     private String decide() {
        if (max <= 0) return "INVALID";
        if (score == null) return "PENDING";
        return inside(score,max) ? "VALID" : "INVALID";
    }

    // Helper: Check both endpoints of 0..max, inclusive.
      // #inside
    private static boolean inside(int score, int max) {
    return score >= 0 && score <= max;
}

    // Testers: replace ? with the answer you calculated. Keep the quotes.
    // Add a second check of your own in the same method. Work out its answer by hand.

    // #case02
    private static void case02() throws Exception {
    // Negative mark is invalid.
    check("INVALID", evaluate(-1, 20));

    // A negative maximum is also invalid.
    check("INVALID", evaluate(0, -1));
}

   // #case03
    private static void case03() throws Exception {
        // Maximum 0 is invalid, even when the mark is blank
        check("INVALID", evaluate(null,0));
        // A zero mark is still invalid when the maximum is 0
        check("INVALID", evaluate(0,0));
    }

    // #case04
    private static void case04() throws Exception {
          //8/8 is at max boudary, so it should return valid
        check("VALID", evaluate(8,8));
         // 9/10 is one below the max boudary, so it should return valid
        check("VALID", evaluate(9,10));
    }

    // #case05
    private static void case05() throws Exception {
        // 10 is above the maximum of 9
        check("INVALID", evaluate(10,9));
        // 1 is the smallest valid maximum, and full marks count
        check("VALID", evaluate(1,1));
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
        System.out.println("A04 / four fixed checks");
        check("VALID", evaluate(25,25));
        check("VALID", evaluate(0,25));
        check("INVALID", evaluate(26,25));
        check("PENDING", evaluate(null,25));
        System.out.println("case02");
        runCase("case02", A04::case02);
        System.out.println("case03");
        runCase("case03", A04::case03);
        System.out.println("case04");
        runCase("case04", A04::case04);
        System.out.println("case05");
        runCase("case05", A04::case05);
        System.out.printf("A04 PASS %d | FAIL %d%n",passed,failed);
        if(failed!=0) System.exit(1);
    }
}
