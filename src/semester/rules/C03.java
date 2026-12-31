package semester.rules;

import java.util.*;

/** CS-352 / C03: Control publication.
 * DRAFT + SUBMIT gives REVIEW. REVIEW + APPROVE gives APPROVED only if verified. APPROVED + RELEASE gives RELEASED only if verified. RELEASED + EDIT gives DRAFT. Block every other pair, including nulls, with BLOCKED. The caller clears verification on edit.
 * To test this file locally, double-click Check.bat. Keep the package line.
 */
public record C03(String state, String event, boolean verified) {
    // The application calls evaluate(). Leave this method unchanged.
    public static String evaluate(String state, String event, boolean verified) {
        return new C03(state, event, verified).decide();
    }

    // Team lead: fix the rule below. Use the inputs, not a fixed answer. Call advance() from this method.
    // #decide
    private String decide() {
        // TODO: Block illegal events consistently. Handle absent states without exceptions.
        if (state.equals("DRAFT") && "SUBMIT".equals(event)) return "REVIEW";
        if (state.equals("RELEASED") && "EDIT".equals(event)) return "DRAFT";
        return verified ? advance(state,event) : "BLOCKED";
    }

    // Helper: For verified input handle APPROVE and RELEASE; otherwise BLOCKED.
    // #advance
    private static String advance(String state, String event) {
        // TODO: fix this helper.
        if (state.equals("REVIEW") && event.equals("APPROVE")) return "APPROVED";
        if (state.equals("APPROVED") && event.equals("RELEASE")) return "RELEASED";
        return "INVALID";
    }

    // Testers: replace ? with the first answer from your card. Keep the quotes.
    // Add a second check of your own in the same method. Work out its answer by hand.

    // #case02
    private static void case02() throws Exception {
        check("?", evaluate("REVIEW","APPROVE",false));
        // Add your second check here: submit when already approved.
    }

    // #case03
    private static void case03() throws Exception {
        check("?", evaluate("RELEASED","EDIT",true));
        // Add your second check here: edit a released mark with false.
    }

    // #case04
    private static void case04() throws Exception {
        check("?", evaluate("APPROVED","RELEASE",false));
        // Add your second check here: a second release attempt.
    }

    // #case05
    private static void case05() throws Exception {
        check("?", evaluate("REVIEW","RELEASE",true));
        // Add your second check here: a request to approve a draft.
    }

    // #case06
    private static void case06() throws Exception {
        check("?", evaluate(null,"SUBMIT",true));
        // Add your second check here: a null event.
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
        System.out.println("C03 / four fixed checks");
        check("REVIEW", evaluate("DRAFT","SUBMIT",false));
        check("APPROVED", evaluate("REVIEW","APPROVE",true));
        check("RELEASED", evaluate("APPROVED","RELEASE",true));
        check("BLOCKED", evaluate("DRAFT","RELEASE",true));
        System.out.println("case02");
        runCase("case02", C03::case02);
        System.out.println("case03");
        runCase("case03", C03::case03);
        System.out.println("case04");
        runCase("case04", C03::case04);
        System.out.println("case05");
        runCase("case05", C03::case05);
        System.out.println("case06");
        runCase("case06", C03::case06);
        System.out.printf("C03 PASS %d | FAIL %d%n",passed,failed);
        if(failed!=0) System.exit(1);
    }
}
