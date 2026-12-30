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
        String[] labels = {"First Year Sem II A", "First Year Sem II B", "First Year Sem II C"};
        String[] files = {
            "BSCS (Morning) 1st Year Semester-II Section-A 2026.xls",
            "BSCS (Morning) 1st Year Semester-II Section-B 2026.xls",
            "BSCS (Morning) 1st Year Semester-II Section-C 2026.xls"
        };
        String[] sheets = {"BSCS", "BSCS", "BSCS"};
        SectionName[] sections = {SectionName.A, SectionName.B, SectionName.C};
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
