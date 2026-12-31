package semester.rules;

import java.util.*;

/** CS-352 / A07: Verify a specific revision.
 * Inputs are IDs. If either is null/blank, both IDs are equal, or role is not exactly TEACHER, return DENIED. Otherwise, nonpositive or unequal revisions give STALE. Only matching positive revisions give VERIFIED.
 * To test this file locally, double-click Check.bat. Keep the package line.
 */
public record A07(String author, String reviewer, String role, int current, int seen) {
    // The application calls evaluate(). Leave this method unchanged.
    public static String evaluate(String author, String reviewer, String role, int current, int seen) {
        return new A07(author, reviewer, role, current, seen).decide();
    }

    // Team lead: fix the rule below. Use the inputs, not a fixed answer. Call independent() from this method.
    // #decide
    private String decide() {
        // TODO: Check reviewer IDs, role and positive revision numbers. Refuse a stale review.
        if (!"TEACHER".equals(role) || !independent(author, reviewer)) return "DENIED";
        return current == seen ? "VERIFIED" : "STALE";
    }

    // Helper: Both IDs must be present, nonblank and different.
    // #independent
    private static boolean independent(String a, String b) {
        // TODO: fix this helper.
        return a != null && b != null && !a.equals(b);
    }

    // Testers: replace ? with the first answer from your card. Keep the quotes.
    // Add a second check of your own in the same method. Work out its answer by hand.

    // #case02
    private static void case02() throws Exception {
        check("?", evaluate("s","t","TEACHER",0,0));
        // Add your second check here: two matching negative revisions.
    }

    // #case03
    private static void case03() throws Exception {
        check("?", evaluate("a","b",null,1,1));
        // Add your second check here: a lowercase role.
    }

    // #case04
    private static void case04() throws Exception {
        check("?", evaluate("a"," ","TEACHER",1,1));
        // Add your second check here: a blank author.
    }

    // #case05
    private static void case05() throws Exception {
        check("?", evaluate("a","b","TEACHER",1,2));
        // Add your second check here: an old review and the same reviewer as author.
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
        System.out.println("A07 / four fixed checks");
        check("VERIFIED", evaluate("s","t","TEACHER",2,2));
        check("DENIED", evaluate("s","s","TEACHER",1,1));
        check("STALE", evaluate("s","t","TEACHER",2,1));
        check("DENIED", evaluate("s","t","STUDENT",2,2));
        System.out.println("case02");
        runCase("case02", A07::case02);
        System.out.println("case03");
        runCase("case03", A07::case03);
        System.out.println("case04");
        runCase("case04", A07::case04);
        System.out.println("case05");
        runCase("case05", A07::case05);
        System.out.printf("A07 PASS %d | FAIL %d%n",passed,failed);
        if(failed!=0) System.exit(1);
    }
}
