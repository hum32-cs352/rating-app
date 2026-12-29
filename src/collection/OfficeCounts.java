package collection;

import domain.SectionName;
import java.io.File;
import java.io.IOException;

public class OfficeCounts {
    public static void main(String[] args) {
        if (args.length < 1 || args[0].isBlank()) {
            System.out.println("BLOCKED: missing roster folder path.");
            System.exit(1);
        }
        File folder = new File(args[0]);
        if (!folder.isDirectory()) {
            System.out.println("BLOCKED: folder not found -^> " + folder.getPath());
            System.exit(1);
        }
        String[] labels = {"Year 2 A", "Year 3 B", "Year 4 A"};
        String[] files = {
            "BSCS ^(Morning^) 2nd Year Section-A 2026^(1^).xls",
            "BSCS ^(Morning^) 3rd Year Section-B 2026^(1^).xls",
            "BSCS ^(Morning^) 4th Year Section-A 2026^(1^).xls"
        };
        String[] sheets = {"BSCS ", "BSCS", "BSCS"};
        SectionName[] sections = {SectionName.A, SectionName.B, SectionName.A};
        AttendanceReader reader = new AttendanceReader();
        boolean failed = false;
        for (int i = 0; i < labels.length; i++) {
            File roster = new File(folder, files[i]);
            if (!roster.isFile()) {
                System.out.println("BLOCKED: missing file -^> " + roster.getPath());
                failed = true;
                continue;
            }
            try {
                Register reg = reader.read(roster, sheets[i], sections[i]);
                System.out.println(labels[i] + " = " + reg.getStudents().size());
            } catch (IOException | IllegalArgumentException ex) {
                System.out.println("FAIL: " + labels[i] + " -^> " + ex.getMessage());
                failed = true;
            }
        }
        if (failed) {
            System.exit(1);
        }
    }
}
