package semester.rules;

import java.util.*;

/** CS-352 / B04: Rank tied results fairly.
 * Index starts at 0. Null array, invalid index or any non-null score outside 0..100 gives INVALID. A blank target gives UNRANKED. Otherwise return 1 plus the count of strictly higher non-null marks. Ties share the same rank.
 * To test this file locally, double-click Check.bat. Keep the package line.
 */
public record B04(Integer[] scores, int index) {
    // The application calls evaluate(). Leave this method unchanged.
    public static String evaluate(Integer[] scores, int index) {
        return new B04(scores, index).decide();
    }

    // Team lead: fix the rule below. Use the inputs, not a fixed answer. Call higher() from this method.
    // #decide
 private String decide() {
        if (scores == null || index < 0 || index >= scores.length) 
            return "INVALID";
        if (scores[index] == null)
            return "UNRANKED";
        return String.valueOf(1 + higher(scores, scores[index]));
    }

    // Helper: Count only nonblank scores above target.
    // #higher
    private static int higher(Integer[] list, int target) {
       
        int n = 0;
        for (Integer x : list) if (x != null && x > target) n++;
        return n;
    }

    // Testers: replace ? with the answer you calculated. Keep the quotes.
    // Add a second check of your own in the same method. Work out its answer by hand.

    // #case02
   private static void case02() throws Exception {
        // Only 10 is higher than 0, so rank is 2
        check("2", evaluate(a(0,0,10),1));
        // Only 100 is higher than 90; tie for second, so rank is 2
        check("2", evaluate(a(100,90,90),1));
    }
    // #case03
    private static void case03() throws Exception {
    check("2", evaluate(a(0,null,100),0));
    // Here only one student has higher marks which is 100. Blank marks are not counted. So rank = 1 + 1 = 2.

    check("INVALID", evaluate(a(10,20),-1));
    // Here index is -1 which is not possible because index starts from 0. So answer is INVALID.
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
        System.out.println("B04 / four fixed checks");
        check("1", evaluate(a(90,90,80,null),0));
        check("3", evaluate(a(90,90,80,null),2));
        check("UNRANKED", evaluate(a(90,null),1));
        check("INVALID", evaluate(a(10),1));
        System.out.println("case02");
        runCase("case02", B04::case02);
        System.out.println("case03");
        runCase("case03", B04::case03);
        System.out.printf("B04 PASS %d | FAIL %d%n",passed,failed);
        if(failed!=0) System.exit(1);
    }
}
