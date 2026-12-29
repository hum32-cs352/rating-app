package pilot.b11.menu;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import pilot.b08.report.CsvReportWriter;
import pilot.b08.report.ReportWriter;
import pilot.b08.report.TextReportWriter;
import java.io.PrintStream;
import java.util.Scanner;
import pilot.b08.report.AssessmentViewer;
import pilot.b08.report.ReportTable;
import pilot.c04.assessment.AssessmentMatrix;

/** Stage 2. Authors send labelled methods plus imports to Abdul Ahad for assembly.
 * Use MenuInput.readOrExit at EVERY prompt. A null result means end the session.
 * All other input errors: explain, return to the menu and keep the last good report.
 */
public final class AssessmentMenuController {
    private final AssessmentMatrix matrix;
    private final AssessmentViewer viewer;
    private ReportTable currentReport;  // null until a report has been displayed

    // Abdul Ahad: reject null dependencies with IllegalArgumentException; store both.
    public AssessmentMenuController(AssessmentMatrix matrix, AssessmentViewer viewer) {
        if (matrix == null || viewer == null) {
            throw new IllegalArgumentException("Matrix and viewer are required");
        }
        this.matrix = matrix;
        this.viewer = viewer;
    }

    // Abdul Ahad: reject null streams. Show course, semester, section, activities
    // and menu. Loop: read a choice, validate it, dispatch and recover from errors.
    // Stop on 0 or EOF, even at a subprompt. Leave caller streams open.
    public void run(Scanner keyboard, PrintStream screen) {
        if (keyboard == null || screen == null) {
            throw new IllegalArgumentException("Input and output are required");
        }
        screen.println(matrix.getCourseCode() + " / " + matrix.getSemester()
                + " / Section " + matrix.getSectionName());
        while (true) {
            showActivities(screen);
            screen.print("Choose: ");
            String line = MenuInput.readOrExit(keyboard);
            if (line == null) {
                return;
            }
            try {
                if (!handleChoice(MenuOption.fromInput(line), keyboard, screen)) {
                    return;
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                screen.println("Error: " + e.getMessage());
            }
        }
    }

    // Hamza: print IDs and names in matrix order; print all options from the enum.
    // Use getColumnIds(), cols() and getAssessment(col).getName().
    private void showActivities(PrintStream screen) {
        screen.println();
        for (int c = 0; c < matrix.cols(); c++) {
            screen.println(matrix.getColumnIds().get(c) + " - "
                    + matrix.getAssessment(c).getName());
        }
        for (MenuOption option : MenuOption.values()) {
            screen.println(option.getCode() + ". " + option.getLabel());
        }
    }

    // Talha: 1 allActivities(); 2 selectedActivities(ids); 3 reflectionAnswers(id).
    // Parse against matrix IDs. For 3, request exactly one reflection. Let the viewer
    // reject non-reflections. For 4/5 return the result of saveReport. For 6 call
    // showLast. Return false for exit/EOF and true to repeat the menu.
    private boolean handleChoice(MenuOption option, Scanner keyboard, PrintStream screen) {
        switch (option) {
            case SHOW_ALL:
                showReport(viewer.allActivities(), screen);
                return true;
            case SELECT_ACTIVITIES:
            case REFLECTION_ANSWERS:
                boolean reflection = option == MenuOption.REFLECTION_ANSWERS;
                screen.print(reflection ? "Reflection ID: " : "Activity IDs (e.g. A3,A1): ");
                String line = MenuInput.readOrExit(keyboard);
                if (line == null) {
                    return false;
                }
                List<String> ids = MenuInput.parseIds(line, matrix.getColumnIds());
                if (reflection && ids.size() != 1) {
                    throw new IllegalArgumentException("Enter exactly one reflection ID");
                }
                showReport(reflection ? viewer.reflectionAnswers(ids.get(0))
                        : viewer.selectedActivities(ids), screen);
                return true;
            case SAVE_CSV:
            case SAVE_TEXT:
                return saveReport(option, keyboard, screen);
            case SHOW_LAST:
                showLast(screen);
                return true;
            default:
                return false;   // EXIT
        }
    }

    // Talha: print report.toText() to screen, then retain that report.
    private void showReport(ReportTable report, PrintStream screen) {
        screen.print(report.toText());
        currentReport = report;
    }

    // Taimoor: 6 prints the last successful report without calling the viewer again.
    // If there is no report yet, ask the teacher to display one first.
    private void showLast(PrintStream screen) {
        if (currentReport == null) {
            screen.println("Display a report first.");
        } else {
            screen.print(currentReport.toText());
        }
    }

    // Taimoor: require currentReport before asking for a path, validate exportPath,
    // create parent directories if needed, and call the corresponding ReportWriter.
    // Use CsvReportWriter or TextReportWriter. Never overwrite an existing file.
    // Handle IOException. Print "Saved: " + path only on success. Preserve the report.
    // Return false for exit/EOF at the path prompt; otherwise return true.
    private boolean saveReport(MenuOption option, Scanner keyboard, PrintStream screen) {
        if (currentReport == null) {
            screen.println("Display a report first.");
            return true;
        }
        screen.print("File path: ");
        String line = MenuInput.readOrExit(keyboard);
        if (line == null) {
            return false;
        }
        Path path = MenuInput.exportPath(line, option);
        if (Files.exists(path)) {
            screen.println("Error: file already exists: " + path);
            return true;
        }
        ReportWriter writer = option == MenuOption.SAVE_CSV
                ? new CsvReportWriter() : new TextReportWriter();
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            writer.write(path, currentReport);
            screen.println("Saved: " + line);
        } catch (IOException e) {
            screen.println("Error: could not save " + path + " (" + e.getClass().getSimpleName() + ")");
        }
        return true;
    }
}
