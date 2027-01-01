package semester.rules;

import java.util.*;

/** CS-352 / A05: Show only a released total.
 * Only the exact state RELEASED can reveal marks. For every other state, including null, return HIDDEN without showing the score. When released, return PENDING for null, INVALID outside 0..100, otherwise n/100.
 * To test this file locally, double-click Check.bat. Keep the package line.
 */
public record A05(String state, Integer total) {
    // The application calls evaluate(). Leave this method unchanged.
    public static String evaluate(String state, Integer total) {
        return new A05(state, total).decide();
    }

    // Team lead: fix the rule below. Use the inputs, not a fixed answer. Call visible() from this method.
    // #decide
     private String decide() {
        if (!visible(state)) return "HIDDEN";
        if (total==null) return "PENDING";
        if (total<0||total>100) return "INVALID";
        return total + "/100";
    }

    // Helper: Allow only the exact release state; null is hidden.
    // #visible
    private static boolean visible(String state){
        return "RELEASED".equals(state);}

    // #case02
    private static void case02() throws Exception{
        check("HIDDEN", evaluate("APPROVED",83));
        // Add your second check here: a draft with a missing total.
        check("HIDDEN", evaluate("DRAFT", null));
    }

    // #case03
    private static void case03() throws Exception {

        // Test 1: A released total greater than 100 is invalid.
        check("INVALID", evaluate("RELEASED", 101));

        // Test 2: A negative released total is also invalid.
        check("INVALID", evaluate("RELEASED", -5));
    }

    // #case04
    private static void case04() throws Exception {
        // Status is missing (null), so marks stay hidden.
        check("HIDDEN", evaluate(null,70));
        // Only exact "RELEASED" counts; lowercase stays hidden.
        check("HIDDEN", evaluate("released",70));
    }

    // #case05
     private static void case05() throws Exception {
        // 100 is the highest legal mark
        check("100/100", evaluate("RELEASED",100));
        // 0 is the lowest legal mark
        check("0/100", evaluate("RELEASED",0));
    }

    // #case06
     private static void case06() throws Exception {
    // A missing mark under review must remain hidden.
    check("HIDDEN", evaluate("REVIEW", null));

    // A mark over 100 must also remain hidden.
    check("HIDDEN", evaluate("REVIEW", 101));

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
        System.out.println("A05 / four fixed checks");
        check("HIDDEN", evaluate("DRAFT",80));
        check("80/100", evaluate("RELEASED",80));
        check("PENDING", evaluate("RELEASED",null));
        check("0/100", evaluate("RELEASED",0));
        System.out.println("case02");
        runCase("case02", A05::case02);
        System.out.println("case03");
        runCase("case03", A05::case03);
        System.out.println("case04");
        runCase("case04", A05::case04);
        System.out.println("case05");
        runCase("case05", A05::case05);
        System.out.println("case06");
        runCase("case06", A05::case06);
        System.out.printf("A05 PASS %d | FAIL %d%n",passed,failed);
        if(failed!=0) System.exit(1);
    }
}
