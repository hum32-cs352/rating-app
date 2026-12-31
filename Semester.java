import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.TimeUnit;
import javax.tools.ToolProvider;

/** Save at rating-app/Semester.java. Run from the repository root, using a JDK. */
public final class Semester {
    private static final Map<String,List<String>> BATCHES = Map.of(
        "C04", List.of("A03","A04","A07","A08","C01","C03","C08","C10"),
        "B09", List.of("A01","A06","A09","B07","C05"),
        "B11", List.of("A05","A10","B04","B06","B10","B12","C02"));
    private static final List<String> TEAMS = BATCHES.values().stream()
            .flatMap(List::stream).sorted().toList();
    private static final String RULE = "semester.rules.";
    private static final String ADAPTER = "semester.data.AdapterChecks";
    private static final String STORE = "semester.store.StoreChecks";
    private static final String SCENARIO = "semester.Scenario";
    private static final String APP = "semester.RatingApp";
    private static final String MENU = "semester.MenuChecks";

    private static void help() {
        System.out.println("""
            Open rating-app (the folder containing src) and use JDK 17:
              java Semester.java team A03    Run one team. Replace A03 with your team ID.
              java Semester.java batch C04   Check one group of teams: C04, B09 or B11.
              java Semester.java adapter     Check the roster and marks import.
              java Semester.java store       Test save, edit and reopen.
              java Semester.java menu        Test B11 on the selected class automatically.
              java Semester.java demo        Run the semester scenario.
              java Semester.java app         Open the interactive application.
              java Semester.java app beta    Open a configured class by alias.
              java Semester.java verify      Run all 20 teams and four integration checks.
            An unfinished rule should fail. Fix its code; never change a supplied check.
            """);
        for (String owner : List.of("C04","B09","B11"))
            System.out.println(owner + ": " + String.join(" ", BATCHES.get(owner)));
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 0 || List.of("help","-h","--help").contains(args[0])) {
            help();
            return;
        }
        List<String> mains = new ArrayList<>();
        String command = args[0];
        String value = args.length == 2 ? args[1] : "";
        if (command.equals("team") && TEAMS.contains(value)) mains.add(RULE + value);
        if (command.equals("batch") && BATCHES.containsKey(value))
            for (String team : BATCHES.get(value)) mains.add(RULE + team);
        if (command.equals("app") && (args.length == 1 || !value.isBlank())) mains.add(APP);
        if (args.length == 1) {
            switch (command) {
                case "adapter" -> mains.add(ADAPTER);
                case "menu" -> mains.add(MENU);
                case "store" -> mains.add(STORE);
                case "demo" -> mains.add(SCENARIO);
                case "verify" -> {
                    for (String team : TEAMS) mains.add(RULE + team);
                    mains.addAll(List.of(ADAPTER, STORE, SCENARIO, MENU));
                }
            }
        }
        if (mains.isEmpty()) {
            System.err.println("Unknown command, team or number of arguments.");
            help();
            System.exit(2);
        }
        System.out.println("Java " + Runtime.version() + " / " + String.join(" ", args));
        if (Runtime.version().feature() != 17)
            System.out.println("NOTE: repeat on JDK 17 before submitting evidence.");
        Path out = Files.createTempDirectory("cs352-classes-");
        boolean passed;
        try {
            passed = check(mains, command, value, out);
        } finally {
            try (var paths = Files.walk(out)) {
                for (Path file : paths.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(file);
            }
        }
        if (!command.equals("app") || !passed)
            System.out.println(String.join(" ", args) + (passed ? " PASS" : " FAIL"));
        if (!passed) System.exit(1);
    }

    private static boolean check(List<String> mains, String command, String value, Path out)
            throws IOException, InterruptedException {
        var compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            System.err.println("Install the full JDK 17, not only the Java runtime.");
            return false;
        }
        List<String> options = new ArrayList<>(List.of("-source", "17", "-target", "17",
                "-encoding", "UTF-8", "-proc:none", "-sourcepath", "src",
                "-classpath", out.toString(), "-d", out.toString()));
        List<String> targets = new ArrayList<>(mains);
        if (command.equals("verify")) targets.add(APP); // compile it, but never start an interactive test
        boolean present = true;
        boolean passed = true;
        for (String target : targets) {
            Path src = Path.of("src", target.replace('.', '/') + ".java");
            if (!Files.isRegularFile(src)) {
                System.err.println("Missing source: " + src);
                present = false;
            } else {
                options.add(src.toString());
                if (target.startsWith(RULE) && Files.readString(src).contains("TODO")) {
                    System.err.println("INCOMPLETE: " + src + " contains TODO");
                    passed = false;
                }
            }
        }
        if (!present || compiler.run(null, null, null, options.toArray(String[]::new)) != 0)
            return false;
        for (String main : mains) {
            System.out.println("Running " + main);
            if (!run(main, value, out)) passed = false;
        }
        return passed;
    }

    private static boolean run(String main, String value, Path out)
            throws IOException, InterruptedException {
        String java = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
        Path exe = Path.of(System.getProperty("java.home"), "bin", java);
        List<String> cmd = new ArrayList<>(List.of(exe.toString(), "-Dfile.encoding=UTF-8",
                "-cp", out.toString(), main));
        if (main.equals(APP) && !value.isEmpty()) cmd.add(value);
        Process child = new ProcessBuilder(cmd).inheritIO().start();
        if (main.equals(APP)) return child.waitFor() == 0;
        if (!child.waitFor(60, TimeUnit.SECONDS)) {
            child.destroyForcibly().waitFor();
            System.err.println(main + " timed out after 60 seconds.");
            return false;
        }
        return child.exitValue() == 0;
    }
}
