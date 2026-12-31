package semester.rules;

import java.util.*;

/** CS-352 / A09: Flag a disputed score.
 * Both numbers must be in 0..100. If either is outside, return INVALID. If equal, return MATCH:n. Otherwise return REVIEW:n. In both outputs n is the teacher’s original mark.
 * To test this file locally, double-click Check.bat. Keep the package line.
 */
public record A09(int teacher, int claim) {
    // The application calls evaluate(). Leave this method unchanged.
    public static String evaluate(int teacher, int claim) {
        return new A09(teacher, claim).decide();
    }

    // Team lead: fix the rule below. Use the inputs, not a fixed answer. Call allowed() from this method.
    // #decide
    private String decide() {
        // TODO: Validate both marks. Never let a claim change the recorded score.
        if (!allowed(teacher)) return "INVALID";
        return (teacher == claim ? "MATCH:" : "REVIEW:") + teacher;
    }

    // Helper: Check the inclusive percentage range.
    // #allowed
    private static boolean allowed(int value) {
        // TODO: fix this helper.
        return value >= 0;
    }

    // Testers: replace ? with the first answer from your card. Keep the quotes.
    // Add a second check of your own in the same method. Work out its answer by hand.

    // #case02
    private static void case02() throws Exception {
        check("?", evaluate(-1,0));
        // Add your second check here: a negative claim.
    }

    // #case03
    private static void case03() throws Exception {
        check("?", evaluate(100,99));
        // Add your second check here: a teacher mark above 100.
    }

    // #case04
    private static void case04() throws Exception {
        check("?", evaluate(20,0));
        // Add your second check here: a nonzero lower claim.
    }

    // #case05
    private static void case05() throws Exception {
        check("?", evaluate(100,100));
        // Add your second check here: an exact nonzero match below 100.
    }

    // #case06
    private static void case06() throws Exception {
        check("?", evaluate(0,100));
        // Add your second check here: two invalid scores together.
    }

    // #case07
    private static void case07() throws Exception {
        check("?", evaluate(50,-1));
        // Add your second check here: a valid claim one point higher.
    }

    // #case08
    private static void case08() throws Exception {
        check("?", evaluate(101,100));
        // Add your second check here: a mark and claim both near 100.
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
        System.out.println("A09 / four fixed checks");
        check("REVIEW:15", evaluate(15,18));
        check("MATCH:15", evaluate(15,15));
        check("INVALID", evaluate(15,101));
        check("MATCH:0", evaluate(0,0));
        System.out.println("case02");
        runCase("case02", A09::case02);
        System.out.println("case03");
        runCase("case03", A09::case03);
        System.out.println("case04");
        runCase("case04", A09::case04);
        System.out.println("case05");
        runCase("case05", A09::case05);
        System.out.println("case06");
        runCase("case06", A09::case06);
        System.out.println("case07");
        runCase("case07", A09::case07);
        System.out.println("case08");
        runCase("case08", A09::case08);
        System.out.printf("A09 PASS %d | FAIL %d%n",passed,failed);
        if(failed!=0) System.exit(1);
    }
}
