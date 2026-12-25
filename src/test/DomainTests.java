package test;

import domain.*;
import domain.midterm.*;
import domain.project.Team;
import domain.reflection.*;
import java.io.File;
import java.util.*;

public final class DomainTests {
    private DomainTests() {
    }

    public static void main(String[] args) throws Exception {
        if (run() != 0)
            throw new AssertionError("One or more checks failed");
    }

    public static int run() {
        int failures = 0;
        failures += AssessmentTestRunner.check("D1", "IllegalArgumentException", DomainTests::blankSeat);
        failures += AssessmentTestRunner.check("D2", "zero kept; 26 rejected", DomainTests::midtermBounds);
        failures += AssessmentTestRunner.check("D3", "None", DomainTests::answerCopy);
        failures += AssessmentTestRunner.check("D4", "C001; read-only", DomainTests::teamCopy);
        return failures;
    }

    private static String blankSeat() throws Exception {
        try {
            new Student("   ", "Demo Student", SectionName.C);
            throw new AssertionError("blank seat was accepted");
        } catch (IllegalArgumentException ex) {
            return "IllegalArgumentException";
        }
    }

    private static String midtermBounds() throws Exception {
        Student student = RepositoryTests.sample().get(0);
        Mid midterm = ServiceTests.mid();
        File script = new File("demo.txt");

        MidtermRecord zeroRecord = new MidtermRecord(student, midterm, 0, script);
        if (Double.compare(zeroRecord.getObtainedMarks(), 0.0) != 0
                || Double.compare(zeroRecord.getPercentage(), 0.0) != 0) {
            throw new AssertionError("expected zero kept, got marks="
                    + zeroRecord.getObtainedMarks() + ", pct=" + zeroRecord.getPercentage());
        }

        boolean rejected26 = false;
        try {
            new MidtermRecord(student, midterm, 26, script);
        } catch (IllegalArgumentException ex) {
            rejected26 = true;
        }
        if (!rejected26) {
            throw new AssertionError("26/25 midterm mark was accepted");
        }
        return "zero kept; 26 rejected";
    }

    private static String answerCopy() throws Exception {
        Map<ReflectionQuestion, String> source = new HashMap<>();
        source.put(ReflectionQuestion.CONSULTATIONS, "None");
        SelfReflection reflection = new SelfReflection(source, "Demo");
        source.put(ReflectionQuestion.CONSULTATIONS, "Once");
        return reflection.getAnswer(ReflectionQuestion.CONSULTATIONS);
    }

    private static String teamCopy() throws Exception {
        List<Student> sample = RepositoryTests.sample();
        Student[] array = new Student[] { sample.get(0), sample.get(1) };
        Team team = new Team("TEAM-D4", Arrays.asList(array));
        array[0] = sample.get(2);

        String keptSeat = team.getMembers().get(0).getSeatNo();
        boolean readOnly = false;
        try {
            team.getMembers().clear();
        } catch (UnsupportedOperationException ex) {
            readOnly = true;
        }
        if (!readOnly) {
            throw new AssertionError("team.getMembers() allowed modification");
        }
        return keptSeat + "; read-only";
    }
}
