package test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

public final class AssessmentTestRunner {
    private AssessmentTestRunner() { }
    private static final List<String> rows = new ArrayList<>();
    private static final List<String> failedIds = new ArrayList<>();
    private static final List<String> EXPECTED_IDS = List.of(
            "D1", "D2", "D3", "D4",
            "R1", "R2", "R3", "R4",
            "S1", "S2", "S3", "S4"
    );

    public static void main(String[] args) throws Exception {
        rows.clear();
        failedIds.clear();
        String commit = args.length == 0 ? "LOCAL" : args[0];
        int failures = DomainTests.run();
        failures += RepositoryTests.run();
        failures += ServiceTests.run();
        finish(commit, failures);
    }

    static int check(String id, String expected, Callable<String> observation) {
        String actual;
        boolean threw = false;
        try {
            actual = observation.call();
        } catch (Exception | AssertionError error) {
            threw = true;
            actual = error.getClass().getSimpleName() + ": " + error.getMessage();
        }
        boolean ok = !threw && expected.equals(actual);
        if (!ok) failedIds.add(id);
        String line = id + " | expected: " + expected + " | actual: " + actual
                + " | " + (ok ? "PASS" : "FAIL");
        rows.add(line);
        System.out.println(line);
        return ok ? 0 : 1;
    }

    private static void finish(String commit, int failures) throws IOException {
        Map<String, Integer> counts = new HashMap<>();
        for (String row : rows) {
            int sep = row.indexOf(" | ");
            String id = sep >= 0 ? row.substring(0, sep) : row;
            counts.merge(id, 1, Integer::sum);
        }

        List<String> problems = new ArrayList<>();
        for (String id : EXPECTED_IDS) {
            int c = counts.getOrDefault(id, 0);
            if (c != 1) {
                problems.add(id + " count=" + c);
            }
        }
        for (String id : counts.keySet()) {
            if (!EXPECTED_IDS.contains(id)) {
                problems.add("unexpected ID " + id);
            }
        }
        if (failures != failedIds.size()) {
            problems.add("failures(" + failures + ") != failedIds.size(" + failedIds.size() + ")");
        }

        int total = rows.size();
        int failed = failedIds.size();
        int passed = total - failed;
        String totals = "PASS " + passed + " | FAIL " + failed + " | TOTAL " + total;
        System.out.println(totals);

        writeReport(commit, totals);

        if (failed > 0 || !problems.isEmpty()) {
            StringBuilder msg = new StringBuilder("C09 run failed: ").append(totals);
            if (!failedIds.isEmpty()) {
                msg.append(" | failedIds=").append(failedIds);
            }
            if (!problems.isEmpty()) {
                msg.append(" | problems=").append(problems);
            }
            throw new AssertionError(msg.toString());
        }
    }

    private static void writeReport(String commit, String totals) throws IOException {
        Path outDir = Path.of("out", "C09");
        Files.createDirectories(outDir);
        String jdk = System.getProperty("java.version");
        String shortCommit = commit.length() > 8 ? commit.substring(0, 8) : commit;
        String runId = "C09-" + shortCommit;

        StringBuilder txt = new StringBuilder();
        txt.append("runId: ").append(runId).append('\n');
        txt.append("testedCommit: ").append(commit).append('\n');
        txt.append("java.version: ").append(jdk).append('\n');
        for (String row : rows) {
            txt.append(row).append('\n');
        }
        txt.append(totals).append('\n');
        txt.append("failedIds: ").append(failedIds).append('\n');
        Files.writeString(outDir.resolve("observed_output.txt"), txt.toString(), StandardCharsets.UTF_8);

        StringBuilder csv = new StringBuilder();
        csv.append("Run ID,Test ID,Suite,Result,Expected,Actual,JDK,Tested commit\r\n");
        for (String row : rows) {
            String[] parts = row.split(" \\| ", 4);
            String id = parts.length > 0 ? parts[0] : "";
            String suite = suiteFor(id);
            String expected = parts.length > 1 ? stripPrefix(parts[1], "expected: ") : "";
            String actual = parts.length > 2 ? stripPrefix(parts[2], "actual: ") : "";
            String status = parts.length > 3 ? parts[3] : "";
            csv.append(csvField(runId)).append(',')
               .append(csvField(id)).append(',')
               .append(csvField(suite)).append(',')
               .append(csvField(status)).append(',')
               .append(csvField(expected)).append(',')
               .append(csvField(actual)).append(',')
               .append(csvField(jdk)).append(',')
               .append(csvField(commit)).append("\r\n");
        }
        Files.writeString(outDir.resolve("observed_output.csv"), csv.toString(), StandardCharsets.UTF_8);
    }

    private static String suiteFor(String id) {
        if (id.startsWith("D")) return "Domain";
        if (id.startsWith("R")) return "Repository";
        if (id.startsWith("S")) return "Service";
        return "Other";
    }

    private static String stripPrefix(String text, String prefix) {
        return text.startsWith(prefix) ? text.substring(prefix.length()) : text;
    }

    private static String csvField(String value) {
        String v = value == null ? "" : value;
        boolean needsQuotes = v.indexOf(',') >= 0 || v.indexOf('"') >= 0
                || v.indexOf('\n') >= 0 || v.indexOf('\r') >= 0;
        if (!needsQuotes) {
            return v;
        }
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }
}