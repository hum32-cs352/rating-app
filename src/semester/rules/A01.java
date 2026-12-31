package semester.rules;

import java.util.*;

/** CS-352 / A01: Read a quoted assessment row.
 * Use the supplied splitCsv(row). It returns null for broken quotes. Expect seat, name, mid, project, final, participation. Reject null, wrong field count, blank seat/name or a pipe anywhere: INVALID. Otherwise join with | and preserve empty marks. Leave the marks as text.
 * To test this file locally, double-click Check.bat. Keep the package line.
 */
public record A01(String row) {
    // The application calls evaluate(). Leave this method unchanged.
    public static String evaluate(String row) {
        return new A01(row).decide();
    }

    // Team lead: fix the rule below. Use the inputs, not a fixed answer.
    // #decide
    private String decide() {
        // TODO: Reject blank IDs, blank names and the reserved delimiter. Preserve empty score fields.
        List<String> fields = splitCsv(row);
        if (fields == null || fields.size() != 6) return "INVALID";
        return String.join("|", fields);
    }

    // Testers: replace ? with the first answer from your card. Keep the quotes.
    // Add a second check of your own in the same method. Work out its answer by hand.

    // #case02
    private static void case02() throws Exception {
        check("?", evaluate("07,\"Jo \"\"Q\"\"\",0,2,,1"));
        // Add your second check here: a quoted name with a missing end quote.
    }

    // Supplied code below. Do not change this section.

    // Supplied parser for one CSV record. No embedded record breaks.
    private static List<String> splitCsv(String s) {
        if (s==null || s.contains("\n") || s.contains("\r")) return null;
        ArrayList<String> parts=new ArrayList<>();
        int i=0;
        while(true){
            StringBuilder value=new StringBuilder();
            if(i<s.length() && s.charAt(i)=='"'){
                i++; boolean closed=false;
                while(i<s.length()){
                    char c=s.charAt(i++);
                    if(c!='"') value.append(c);
                    else if(i<s.length() && s.charAt(i)=='"'){i++;value.append('"');}
                    else {closed=true;break;}
                }
                if(!closed || i<s.length() && s.charAt(i)!=',')return null;
            } else {
                while(i<s.length() && s.charAt(i)!=','){
                    if(s.charAt(i)=='"')return null;
                    value.append(s.charAt(i++));
                }
            }
            parts.add(value.toString());
            if(i==s.length())return parts;
            i++;
        }
    }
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
        System.out.println("A01 / four fixed checks");
        check("001|Demo, Kim|20|21|24|15", evaluate("001,\"Demo, Kim\",20,21,24,15"));
        check("S1|Jo|0|1||3", evaluate("S1,Jo,0,1,,3"));
        check("INVALID", evaluate("S1,,0,1,2,3"));
        check("INVALID", evaluate("bad,row"));
        System.out.println("case02");
        runCase("case02", A01::case02);
        System.out.printf("A01 PASS %d | FAIL %d%n",passed,failed);
        if(failed!=0) System.exit(1);
    }
}
