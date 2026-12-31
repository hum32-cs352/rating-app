package semester.rules;

import java.util.*;

/** CS-352 / B10: Route menu actions.
 * 0 EXIT; 1 ALL; 2 SELECT; 3 REFLECTION. Choices 4 CSV, 5 TXT and 6 LAST need a currently visible table. Without it these three return BLOCKED. Unknown choices give INVALID.
 * To test this file locally, double-click Check.bat. Keep the package line.
 */
public record B10(int choice, boolean displayed) {
    // The application calls evaluate(). Leave this method unchanged.
    public static String evaluate(int choice, boolean displayed) {
        return new B10(choice, displayed).decide();
    }

    // Team lead: fix the rule below. Use the inputs, not a fixed answer. Call needsTable() from this method.
    // #decide
    private String decide() {
        // TODO: Guard Show last before display and distinguish unknown actions from exit.
        if (needsTable(choice) && !displayed) return "BLOCKED";
        return switch(choice) {
            case 1 -> "ALL"; case 2 -> "SELECT"; case 3 -> "REFLECTION";
            case 4 -> "CSV"; case 5 -> "TXT"; case 6 -> "LAST"; default -> "EXIT";
        };
    }

    // Helper: Identify choices that use an existing table.
    // #needsTable
    private static boolean needsTable(int choice) {
        // TODO: fix this helper.
        return choice == 4 || choice == 5;
    }

    // Testers: replace ? with the first answer from your card. Keep the quotes.
    // Add a second check of your own in the same method. Work out its answer by hand.

    // #case02
    private static void case02() throws Exception {
        check("?", evaluate(6,false));
        // Add your second check here: show last after display.
    }

    // #case03
    private static void case03() throws Exception {
        check("?", evaluate(0,true));
        // Add your second check here: an unknown action.
    }

    // #case04
    private static void case04() throws Exception {
        check("?", evaluate(5,false));
        // Add your second check here: request reflection after a table.
    }

    // #case05
    private static void case05() throws Exception {
        check("?", evaluate(3,false));
        // Add your second check here: a negative command.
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
        System.out.println("B10 / four fixed checks");
        check("BLOCKED", evaluate(4,false));
        check("CSV", evaluate(4,true));
        check("TXT", evaluate(5,true));
        check("SELECT", evaluate(2,false));
        System.out.println("case02");
        runCase("case02", B10::case02);
        System.out.println("case03");
        runCase("case03", B10::case03);
        System.out.println("case04");
        runCase("case04", B10::case04);
        System.out.println("case05");
        runCase("case05", B10::case05);
        System.out.printf("B10 PASS %d | FAIL %d%n",passed,failed);
        if(failed!=0) System.exit(1);
    }
}
