package semester;

import pilot.b08.report.AssessmentViewer;
import pilot.b08.report.RecordFormatter;
import pilot.b11.menu.AssessmentMenuController;
import pilot.c04.assessment.AssessmentRecord;
import java.util.Scanner;
import java.nio.file.Path;
import java.io.*;

public final class RatingApp {
    // Same selected course, C04 matrix and result revisions as the new workflow.
    static void viewer(Session session,Scanner keyboard,PrintStream out) {
        ResultService service=session.service;
        var matrix=service.data.matrix();
        var viewer=new AssessmentViewer(matrix);
        viewer.addFormatter(new RecordFormatter(){
            public boolean supports(AssessmentRecord record) {return record!=null;}
            public String format(AssessmentRecord record) {
                String seat=record.getStudent().getSeatNo();
                var marks=service.data.marks(seat);
                Integer points=switch(record.getAssessment().getId()){
                    case "mid"->marks.mid();
                    case "project"->marks.project();
                    case "exam"->service.current(seat).exam();
                    case "participation"->marks.participation();
                    default->null;
                };
                return points==null?"Pending":points.toString();
            }
        });
        new AssessmentMenuController(matrix,viewer).run(keyboard,out);
    }
    static void run(Session s, Scanner keyboard, PrintStream out) throws IOException {
        out.println("RATING APP   "+s.service.data.key());
        out.println(Session.HELP);
        out.println(s.status());
        while(keyboard.hasNextLine()) {
            String command=keyboard.nextLine();
            if(command.strip().equalsIgnoreCase("viewer")){
                viewer(s,keyboard,out);out.println("BACK TO RESULTS");continue;
            }
            String message=s.command(command);
            if(message.equals("EXIT"))return;
            out.println(message);
        }
    }
    public static void main(String[] args) throws Exception {
        String alias=args.length==0?"alpha":args[0];
        Path dir=Path.of("out","semester");
        run(new Session(alias,dir),new Scanner(System.in),System.out);
    }
}

