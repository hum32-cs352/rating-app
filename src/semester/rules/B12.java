package semester.rules;

import java.util.*;

/** CS-352 / B12: Recover from invalid input.
 * Null means end of input: EXIT. Strip outer whitespace. A single 0 gives EXIT. Return a single digit 1..6 unchanged. Anything else, including a blank or 01, gives RETRY. Do not read the keyboard inside evaluate().
 * To test this file locally, double-click Check.bat. Keep the package line.
 */
public record B12(String input) {
    // The application calls evaluate(). Leave this method unchanged.
    public static String evaluate(String input) {
        return new B12(input).decide();
    }

    // Team lead: fix the rule below. Use the inputs, not a fixed answer. Call action() from this method.
    // #decide
    private String decide() {
        // TODO: Handle padded choices and reject multi-character inputs before routing.
        if (input == null || input.equals("0")) return "EXIT";
        return action(input) ? input : "RETRY";
    }

    // Helper: Accept exactly one character from 1 through 6.
    // #action
    private static boolean action(String text) {
        // TODO: fix this helper.
        return text.matches("[1-6]+");
    }

    // Testers: replace ? with the first answer from your card. Keep the quotes.
    // Add a second check of your own in the same method. Work out its answer by hand.

    // #case02
    private static void case02() throws Exception {
        check("?", evaluate("01"));
        // Add your second check here: a signed number.
    }

    // #case03
    private static void case03() throws Exception {
        check("?", evaluate(""));
        // Add your second check here: an action with tabs on both sides.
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
        System.out.println("B12 / four fixed checks");
        check("EXIT", evaluate(null));
        check("EXIT", evaluate(" 0 "));
        check("RETRY", evaluate("x"));
        check("4", evaluate(" 4 "));
        System.out.println("case02");
        runCase("case02", B12::case02);
        System.out.println("case03");
        runCase("case03", B12::case03);
        System.out.printf("B12 PASS %d | FAIL %d%n",passed,failed);
        if(failed!=0) System.exit(1);
    }
}
