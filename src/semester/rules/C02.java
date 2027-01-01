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
        if (scores == null) return "INVALID";
        long sum = 0; int n = 0;
        for (Integer p : scores) {
            if (p == null) continue;
            if (p < 0 || p > 100) return "INVALID";
            sum += p;
            n++;
        }
        return n == 0 ? "0:NA" : n + ":" + mean(sum, n);
    }


    // Helper: Format a nonempty mean with one decimal and Locale.ROOT.
    // #mean
    private static String mean(long sum, int n) {
        double value = java.math.BigDecimal.valueOf(sum)
                .divide(java.math.BigDecimal.valueOf(n), 1, java.math.RoundingMode.HALF_UP)
                .doubleValue();
        return String.format(Locale.ROOT, "%.1f", value);
    }

    // Testers: replace ? with the answer you calculated. Keep the quotes.
    // Add a second check of your own in the same method. Work out its answer by hand.

    // #case02
    private static void case02() throws Exception {
        // Two null entries are ignored, leaving 0 valid marks -> 0:NA.
        check("0:NA", evaluate(a(null,null)));
        // Add your second check here: a blank beside two zeros.
        // The null is ignored and both zeros count: sum 0, count 2, mean 0.0 -> 2:0.0.
        check("2:0.0", evaluate(a(null,0,0)));
    }

   // #case03
    private static void case03() throws Exception {
        // Sum 5 divided by 3 is 1.666..., rounded half-up to 1.7 -> 3:1.7.
        check("3:1.7", evaluate(a(1,2,2)));
        // Add your second check here: a mean rounded down.
        // Sum 4 divided by 3 is 1.333..., rounded down to 1.3 -> 3:1.3.
        check("3:1.3", evaluate(a(1,1,2)));
    }


     // #case04
    private static void case04() throws Exception {
        // Sum 100 divided by 2 is 50.0 -> 2:50.0.
        check("2:50.0", evaluate(a(100,0)));
        // Add your second check here: one score out of range.
        // 105 is above 100, so the input is rejected as INVALID.
        check("INVALID", evaluate(a(50,105)));
    }



    // #case05
    private static void case05() throws Exception {
        // -1 is below 0, so the input is rejected as INVALID.
        check("INVALID", evaluate(a(-1,20)));
        // Add your second check here: a zero with two valid scores.
        // Zero counts: sum 0+30+60=90, count 3, mean 30.0 -> 3:30.0.
        check("3:30.0", evaluate(a(0,30,60)));
    }


   // #case06
    private static void case06() throws Exception {
        // Sum 9 divided by 4 is 2.25, rounded half-up to 2.3 -> 4:2.3.
        check("4:2.3", evaluate(a(1,2,3,3)));
        // Add your second check here: a single valid score at the upper limit.
        // 100 is valid (0..100): count 1, mean 100.0 -> 1:100.0.
        check("1:100.0", evaluate(a(100)));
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
