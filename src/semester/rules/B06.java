package semester.rules;

import java.util.*;

/** CS-352 / B06: Protect a student result.
 * Return ALLOW only for equal, non-null and nonblank IDs in the exact state RELEASED. Otherwise DENY. Compare the complete IDs, case sensitively. A matching seat in another class is a different identity.
 * To test this file locally, double-click Check.bat. Keep the package line.
 */
public record B06(String owner, String requester, String state) {
    // The application calls evaluate(). Leave this method unchanged.
    public static String evaluate(String owner, String requester, String state) {
        return new B06(owner, requester, state).decide();
    }

    // Team lead: fix the rule below. Use the inputs, not a fixed answer. Call same() from this method.
    // #decide
    private String decide() {
        // TODO: Deny blank IDs and nulls. Keep all checks case-sensitive and fail closed.
        if (!same(owner,requester)) return "DENY";
        return state.equals("RELEASED") ? "ALLOW" : "DENY";
    }

    // Helper: Require two identical nonblank full IDs.
    // #same
    private static boolean same(String a, String b) {
        // TODO: fix this helper.
        return a != null && a.equals(b);
    }

    // Testers: replace ? with the first answer from your card. Keep the quotes.
    // Add a second check of your own in the same method. Work out its answer by hand.

    // #case02
    private static void case02() throws Exception {
        check("?", evaluate("a","A","RELEASED"));
        // Add your second check here: different full IDs for the same seat, e.g. "2026/S01" and "2027/S01".
    }

    // #case03
    private static void case03() throws Exception {
        check("?", evaluate(" "," ","RELEASED"));
        // Add your second check here: a null requester.
    }

    // #case04
    private static void case04() throws Exception {
        check("?", evaluate("K","K","APPROVED"));
        // Add your second check here: the correct owner after release.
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
        System.out.println("B06 / four fixed checks");
        check("ALLOW", evaluate("A/01","A/01","RELEASED"));
        check("DENY", evaluate("A/01","B/01","RELEASED"));
        check("DENY", evaluate("A/01","A/01","DRAFT"));
        check("DENY", evaluate(null,null,"RELEASED"));
        System.out.println("case02");
        runCase("case02", B06::case02);
        System.out.println("case03");
        runCase("case03", B06::case03);
        System.out.println("case04");
        runCase("case04", B06::case04);
        System.out.printf("B06 PASS %d | FAIL %d%n",passed,failed);
        if(failed!=0) System.exit(1);
    }
}
