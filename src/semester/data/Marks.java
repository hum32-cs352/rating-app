package semester.data;

/** Points already earned. Null means not yet recorded, never zero. */
public record Marks(Integer mid, Integer project, Integer exam, Integer participation) {}
