package pilot.b11.menu;

import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;
import java.util.function.Supplier;
/**
 * Khubaib: write the stage 1 checks. No viewer imports, no JUnit, no real file writes.
 * Simulate a menu loop with Scanner input. Check 0, end of input, invalid choice then
 * valid choice, each option, A3,A1, A5 from a supplied list, blank/unknown/repeated
 * IDs (also a trailing comma) and valid/invalid CSV/TXT paths.
 * Print expected, actual and PASS/FAIL per case and totals. Fail if any case fails.
 */
public final class MenuInputTest {
    private MenuInputTest() { }

    public static void main(String[] args) {
        for (int code = 0; code <= 6; code++) {
            String text = " " + code + " ";
            check("option" + text, String.valueOf(code),
                    () -> String.valueOf(MenuOption.fromInput(text).getCode()));
        }
        for (String bad : new String[] {"", " ", "9", "x", "01", null}) {
            check("bad option " + bad, "REJECTED",
                    () -> String.valueOf(MenuOption.fromInput(bad)));
        }
        Scanner input = new Scanner("9\n 2 \n\n0\n");
        check("invalid choice", "REJECTED",
                () -> String.valueOf(MenuOption.fromInput(MenuInput.readOrExit(input))));
        check("then valid", "SELECT_ACTIVITIES",
                () -> String.valueOf(MenuOption.fromInput(MenuInput.readOrExit(input))));
        check("blank line", "", () -> MenuInput.readOrExit(input));
        check("zero", "null", () -> String.valueOf(MenuInput.readOrExit(input)));
        check("end of input", "null", () -> String.valueOf(MenuInput.readOrExit(input)));

        List<String> ids = List.of("A1", "A2", "A3", "A4", "A5");
        check("order", "[A3, A1]", () -> MenuInput.parseIds(" A3 , A1 ", ids).toString());
        check("fifth", "[A5]", () -> MenuInput.parseIds("A5", ids).toString());
        for (String bad : new String[] {"", " ", "A1,", "A1,,A2", "A1,A1", "A9", "a1", null}) {
            check("bad ids " + bad, "REJECTED", () -> MenuInput.parseIds(bad, ids).toString());
        }
        path("out/a.csv", MenuOption.SAVE_CSV, true);
        path("a.txt", MenuOption.SAVE_TEXT, true);
        path("", MenuOption.SAVE_CSV, false);
        path(null, MenuOption.SAVE_CSV, false);
        path(".csv", MenuOption.SAVE_CSV, false);
        path("a.txt", MenuOption.SAVE_CSV, false);
        path("a.csv", MenuOption.SAVE_TEXT, false);
        path("a\0.csv", MenuOption.SAVE_CSV, false);
        path("a.csv", MenuOption.SHOW_ALL, false);

        System.out.println("PASS " + passed + ", FAIL " + failed);
        if (failed > 0) {
            throw new AssertionError(failed + " input checks failed");
        }
    }

    private static int passed;
    private static int failed;

    private static void path(String line, MenuOption option, boolean valid) {
        check("path " + line + " " + option, valid ? Path.of(line).toString() : "REJECTED",
                () -> MenuInput.exportPath(line, option).toString());
    }

    private static void check(String name, String expected, Supplier<String> test) {
        String actual;
        try {
            actual = test.get();
        } catch (IllegalArgumentException e) {
            actual = "REJECTED";
        }
        boolean ok = expected.equals(actual);
        if (ok) {
            passed++;
        } else {
            failed++;
        }
        System.out.println((ok ? "PASS " : "FAIL ") + name
                + " | expected " + expected + " | actual " + actual);
    }
}
