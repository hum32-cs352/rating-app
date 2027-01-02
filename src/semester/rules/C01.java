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
        if (max <= 0) return "INVALID";
        if (points == null) return "PENDING";
        if (points < 0 || points > max) return "INVALID";
        return rounded(points, max) + "%";
    }

    // Helper: Round after multiplication by 100.0; half rounds up.
    // #rounded
    private static long rounded(int points, int max) {
        // Multiply by 100.0 to keep decimals, then round once at the end.
        return Math.round(100.0 * points / max);
    }

    // Testers: replace ? with the answer you calculated. Keep the quotes.
    // Add a second check of your own in the same method. Work out its answer by hand.

    // #case02

    private static void case02() throws Exception {
        // 1/8 is 12.5%, and half rounds up to 13%.
        check("13%", evaluate(1,8));
        // 31/250 is 12.4%, just below the halfway point, so it gives 12%.
        check("12%", evaluate(31,250));
    }

    // #case03
private static void case03() throws Exception {
        check("33%", evaluate(1, 3)); // 1/3 x 100 = 33.33, rounded to 33%
        check("75%", evaluate(3, 4)); // 3/4 x 100 = 75%
    }

    // #case04
    private static void case04() throws Exception {
    	check("100%", evaluate(8,8));   // 8/8 x 100 = 100%
    	check("100%", evaluate(10,10)); // 10/10 x 100 = 100%
    }

    // #case05
    private static void case05() throws Exception {
        check("INVALID", evaluate(2,1)); // 2 points are more than the maximum 1
        check("INVALID", evaluate(null,0)); // maximum 0 is invalid, even when points are blank
    }

    // #case06
    private static void case06() throws Exception {
        //Negative marks are not allowed
        check("INVALID", evaluate(-1,4));
        // Large valid point value
       check("100%",evaluate(2000000000,2000000000));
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
