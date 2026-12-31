package semester.rules;

import java.util.*;

/** CS-352 / C02: Summarize a class.
 * Null array or any mark outside 0..100 gives INVALID. Ignore null entries. Return count:mean to one decimal place, using a decimal point and half-up rounding. If there are no marked entries return 0:NA.
 * To test this file locally, double-click Check.bat. Keep the package line.
 */
public record C02(Integer[] scores) {
    // The application calls evaluate(). Leave this method unchanged.
    public static String evaluate(Integer[] scores) {
        return new C02(scores).decide();
    }

    // Team lead: fix the rule below. Use the inputs, not a fixed answer. Call mean() from this method.
    // #decide
    private String decide() {
        // TODO: Reject invalid scores. Preserve zeros and fix integer truncation in the mean.
        long sum = 0; int n = 0;
        for (Integer p : scores) if (p != null) { sum += p; n++; }
        return n == 0 ? "0:NA" : n + ":" + mean(sum,n);
    }

    // Helper: Format a nonempty mean with one decimal and Locale.ROOT.
    // #mean
    private static String mean(long sum, int n) {
        // TODO: fix this helper.
        return String.format(Locale.ROOT, "%.1f", (double)(sum / n));
    }

    // Testers: replace ? with the first answer from your card. Keep the quotes.
    // Add a second check of your own in the same method. Work out its answer by hand.

    // #case02
    private static void case02() throws Exception {
        check("?", evaluate(a(null,null)));
        // Add your second check here: a blank beside two zeros.
    }

    // #case03
    private static void case03() throws Exception {
        check("?", evaluate(a(1,2,2)));
        // Add your second check here: a mean rounded down.
    }

    // #case04
    private static void case04() throws Exception {
        check("?", evaluate(a(100,0)));
        // Add your second check here: one score out of range.
    }

    // #case05
    private static void case05() throws Exception {
        check("?", evaluate(a(-1,20)));
        // Add your second check here: a zero with two valid scores.
    }

    // #case06
    private static void case06() throws Exception {
        check("?", evaluate(a(1,2,3,3)));
        // Add your second check here: a single valid score at the upper limit.
    }

    // Supplied code below. Do not change this section.
    static Integer[] a(Integer... values) {return values;}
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
        System.out.println("C02 / four fixed checks");
        check("3:10.0", evaluate(a(0,10,20,null)));
        check("0:NA", evaluate(a()));
        check("1:0.0", evaluate(a(0)));
        check("INVALID", evaluate(a(101)));
        System.out.println("case02");
        runCase("case02", C02::case02);
        System.out.println("case03");
        runCase("case03", C02::case03);
        System.out.println("case04");
        runCase("case04", C02::case04);
        System.out.println("case05");
        runCase("case05", C02::case05);
        System.out.println("case06");
        runCase("case06", C02::case06);
        System.out.printf("C02 PASS %d | FAIL %d%n",passed,failed);
        if(failed!=0) System.exit(1);
    }
}
