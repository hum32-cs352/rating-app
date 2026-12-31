package semester.rules;

import java.util.*;

/** CS-352 / A03: Calculate the course total.
 * Limits in order: midterm 25, project 25, exam 30, participation 20.
 * If any supplied mark is below zero or above its maximum, return INVALID even if another is missing. Otherwise a null means PENDING. With all four present, return the sum as plain digits. Zero is a real mark.
 * To test this file locally, double-click Check.bat. Keep the package line.
 */
public record A03(Integer mid, Integer project, Integer exam, Integer participation) {
    // The application calls evaluate(). Leave this method unchanged.
    public static String evaluate(Integer mid, Integer project, Integer exam, Integer participation) {
        return new A03(mid, project, exam, participation).decide();
    }

    // Team lead: fix the rule below. Use the inputs, not a fixed answer. Call bad() from this method.
    // #decide
    private String decide() {
        // TODO: Validate all four maxima before treating a mark as missing.
        if (mid == null || project == null || exam == null || participation == null) return "PENDING";
        return String.valueOf(mid + project + exam + participation);
    }

    // Helper: Return true only for a supplied mark outside 0..max.
    // #bad
    private static boolean bad(Integer mark, int max) {
        // TODO: fix this helper.
        return false;
    }

    // Testers: replace ? with the first answer from your card. Keep the quotes.
    // Add a second check of your own in the same method. Work out its answer by hand.

    // #case02
    private static void case02() throws Exception {
        check("?", evaluate(25,25,30,20));
        // Add your second check here: a single point over the final cap.
    }

    // #case03
    private static void case03() throws Exception {
        check("?", evaluate(20,21,27,15));
        // Add your second check here: a recorded zero final.
    }

    // #case04
    private static void case04() throws Exception {
        check("?", evaluate(null,20,31,1));
        // Add your second check here: a missing project with a negative midterm.
    }

    // #case05
    private static void case05() throws Exception {
        check("?", evaluate(1,-1,0,0));
        // Add your second check here: one point below the midterm maximum.
    }

    // #case06
    private static void case06() throws Exception {
        check("?", evaluate(0,0,0,21));
        // Add your second check here: a full participation mark with a zero final.
    }

    // #case07
    private static void case07() throws Exception {
        check("?", evaluate(0,0,0,null));
        // Add your second check here: an all-valid low total.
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
        System.out.println("A03 / four fixed checks");
        check("80", evaluate(20,21,24,15));
        check("PENDING", evaluate(20,21,null,15));
        check("INVALID", evaluate(26,0,0,0));
        check("0", evaluate(0,0,0,0));
        System.out.println("case02");
        runCase("case02", A03::case02);
        System.out.println("case03");
        runCase("case03", A03::case03);
        System.out.println("case04");
        runCase("case04", A03::case04);
        System.out.println("case05");
        runCase("case05", A03::case05);
        System.out.println("case06");
        runCase("case06", A03::case06);
        System.out.println("case07");
        runCase("case07", A03::case07);
        System.out.printf("A03 PASS %d | FAIL %d%n",passed,failed);
        if(failed!=0) System.exit(1);
    }
}
