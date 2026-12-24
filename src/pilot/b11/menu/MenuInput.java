package pilot.b11.menu;

import java.util.ArrayList;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/** Stage 1. Each author sends just their method and any imports to Abdul Ahad. */
public final class MenuInput {
    private MenuInput() { }

    /** Abdul Ahad: read a whole line and strip outer whitespace.
     * Return null only for a line equal to "0" or end of input. Keep the scanner open.
     * Pass a blank line back as "" so the caller can report invalid input.
     */
    public static String readOrExit(Scanner keyboard) {
        if (!keyboard.hasNextLine()) {
            return null;
        }
        String line = keyboard.nextLine().strip();
        return line.equals("0") ? null : line;
    }

    /** Talha Javed: split on commas, retaining empty fields. Trim each ID.
     * Accept only distinct, case-sensitive IDs in available, in the typed order.
     * Reject nulls, blanks, duplicates and unknown IDs with IllegalArgumentException.
     * Do not modify available. For a reflection ask for precisely one ID.
     */
    public static List<String> parseIds(String line, List<String> available) {
        if (line == null || available == null) {
            throw new IllegalArgumentException("Activity IDs are required");
        }
        List<String> ids = new ArrayList<>();
        for (String part : line.split(",", -1)) {   // -1 keeps empty fields
            String id = part.strip();
            if (id.isEmpty()) {
                throw new IllegalArgumentException("Empty activity ID");
            }
            if (!available.contains(id)) {
                throw new IllegalArgumentException("Unknown activity ID: " + id);
            }
            if (ids.contains(id)) {
                throw new IllegalArgumentException("Repeated activity ID: " + id);
            }
            ids.add(id);
        }
        return ids;
    }

    /** Muhammad Taimoor Haleem: validate the text without writing a file.
     * Require a nonempty file name before .csv for SAVE_CSV or .txt for SAVE_TEXT.
     * Reject nulls, blank or invalid paths, a wrong suffix and non-save choices
     * with IllegalArgumentException. Return the Path on success.
     */
    public static Path exportPath(String line, MenuOption option) {
        if (option != MenuOption.SAVE_CSV && option != MenuOption.SAVE_TEXT) {
            throw new IllegalArgumentException("Not a save option");
        }
        String suffix = option == MenuOption.SAVE_CSV ? ".csv" : ".txt";
        if (line == null || line.isBlank() || line.endsWith("/") || line.endsWith("\\")) {
            throw new IllegalArgumentException("A file name is required");
        }
        Path path = Path.of(line.strip());   // invalid paths throw IllegalArgumentException
        Path file = path.getFileName();
        String name = file == null ? "" : file.toString();
        if (!name.endsWith(suffix)
                || name.substring(0, name.length() - suffix.length()).isBlank()) {
            throw new IllegalArgumentException("Use a file name ending in " + suffix);
        }
        return path;
    }
}
