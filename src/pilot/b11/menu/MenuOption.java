package pilot.b11.menu;

// Hamza Ahmed Khan: add the six other constants before EXIT, following UML tab 2.
public enum MenuOption {
    SHOW_ALL(1, "All"),
    SELECT_ACTIVITIES(2, "Select"),
    REFLECTION_ANSWERS(3, "Reflection answers"),
    SAVE_CSV(4, "Save CSV"),
    SAVE_TEXT(5, "Save TXT"),
    SHOW_LAST(6, "Show last"),
    EXIT(0, "Exit");

    private final int code;
    private final String label;

    MenuOption(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    /** Accept a single digit 0 to 6 after stripping outer whitespace.
     * Reject all other input (including null and blank) with IllegalArgumentException.
     */
    public static MenuOption fromInput(String line) {
        if (line != null) {
            String text = line.strip();
            for (MenuOption option : values()) {
                if (text.equals(String.valueOf(option.code))) {
                    return option;
                }
            }
        }
        throw new IllegalArgumentException("Choose a number from 0 to 6");
    }
}
