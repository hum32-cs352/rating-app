package semester.rules;

import java.util.*;

/** CS-352 / C05: Check weekly evidence.
 * For this exercise required is 1..52. Null array, invalid required or any week outside 1..required gives INVALID. Duplicates count once. Return COMPLETE for all weeks present, otherwise INCOMPLETE. Order is irrelevant.
 * To test this file locally, double-click Check.bat. Keep the package line.
 */
public record C05(int[] weeks, int required) {
    // The application calls evaluate(). Leave this method unchanged.
    public static String evaluate(int[] weeks, int required) {
        return new C05(weeks, required).decide();
    }

    // Team lead: fix the rule below. Use the inputs, not a fixed answer. Call distinct() from this method.
    // #decide
    private String decide() {
        // TODO: Count distinct weeks only. Check each week and the required range.
        if (weeks == null || required < 1) return "INVALID";
        return distinct(weeks) == required ? "COMPLETE" : "INCOMPLETE";
    }

    // Helper: Count each week once even when repeated.
    // #distinct
    private static int distinct(int[] weeks) {
        // TODO: fix this helper.
        return weeks.length;
    }

    // Testers: replace ? with the first answer from your card. Keep the quotes.
    // Add a second check of your own in the same method. Work out its answer by hand.

    // #case02
    private static void case02() throws Exception {
        check("?", evaluate(w(2,1),2));
        // Add your second check here: three weeks out of order.
    }

    // #case03
    private static void case03() throws Exception {
        check("?", evaluate(w(1,2,2),2));
        // Add your second check here: a duplicate hiding a missing week.
    }

    // #case04
    private static void case04() throws Exception {
        check("?", evaluate(w(1,3),2));
        // Add your second check here: a nonpositive week.
    }

    // #case05
    private static void case05() throws Exception {
        check("?", evaluate(w(1),0));
        // Add your second check here: a requirement above 52.
    }

    // #case06
    private static void case06() throws Exception {
        check("?", evaluate(w(1,3),3));
        // Add your second check here: a valid one-week portfolio.
    }

    // Supplied code below. Do not change this section.
    static int[] w(int... values) {return values;}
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
        System.out.println("C05 / four fixed checks");
        check("COMPLETE", evaluate(w(1,2),2));
        check("INCOMPLETE", evaluate(w(1,1),2));
        check("INCOMPLETE", evaluate(w(),2));
        check("INVALID", evaluate(w(0),1));
        System.out.println("case02");
        runCase("case02", C05::case02);
        System.out.println("case03");
        runCase("case03", C05::case03);
        System.out.println("case04");
        runCase("case04", C05::case04);
        System.out.println("case05");
        runCase("case05", C05::case05);
        System.out.println("case06");
        runCase("case06", C05::case06);
        System.out.printf("C05 PASS %d | FAIL %d%n",passed,failed);
        if(failed!=0) System.exit(1);
    }
}
