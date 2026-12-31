package semester;

import semester.data.*;
import semester.store.Snapshot;
import semester.rules.*;
import java.nio.file.*;
import java.io.IOException;
import java.util.*;

public final class Session {
    public static final Path INPUT=Path.of("handoff","semester","demo");
    final ResultService service;
    private final Path exports;
    private String seat;
    private String last;

    public Session(String alias, Path folder) throws IOException {
        CourseData course=CourseData.load(INPUT,alias,A01::evaluate);
        if(course.seats().isEmpty())throw new IOException("Empty class");
        service=new ResultService(course,folder.resolve("history"));
        seat=course.seats().get(0);
        exports=folder.resolve("exports");
    }
    public String status() {
        Snapshot s=service.current(seat);
        return seat+" r"+s.revision()+" "+s.state()+" total="+service.total(seat);
    }
    private static void arity(String[] a,int n) {
        if(a.length!=n)throw new IllegalArgumentException("Wrong number of arguments");
    }
    public String command(String line) throws IOException {
        if(line==null)return "EXIT";
        String[] a=line.strip().split("\\s+");
        String action=a[0].toLowerCase(Locale.ROOT);
        try{
            switch(action){
                case "help": return HELP;
                case "seats": return String.join(", ",service.data.seats());
                case "select": {
                    arity(a,2); service.current(a[1]); seat=a[1];last=null;return status();
                }
                case "show": arity(a,1);return status();
                case "project": arity(a,1);return service.project(seat);
                case "submit": {
                    if(a.length<2)return "Enter completed weeks, e.g. submit 1 2";
                    return service.submit(seat,Arrays.stream(a).skip(1).mapToInt(Integer::parseInt).toArray());
                }
                case "approve": arity(a,3);return service.approve(seat,a[1],Integer.parseInt(a[2]));
                case "release": arity(a,1);return service.release(seat);
                case "edit": {
                    arity(a,2);String outcome=service.edit(seat,Integer.valueOf(a[1]));
                    if(outcome.equals("DRAFT"))last=null;
                    return outcome;
                }
                case "view": {
                    arity(a,2);String text=service.view(seat,service.data.key(),a[1]);
                    last=text.endsWith("/100")?text:null;return text;
                }
                case "claim": arity(a,2);return service.claim(seat,Integer.parseInt(a[1]));
                case "feedback": arity(a,1);return service.feedback(seat);
                case "summary": arity(a,1);return service.summary(seat);
                case "exit":return "EXIT";
                default: return receipt(line);
            }
        }catch(IllegalArgumentException e){return "RETRY: "+e.getMessage();}
    }
    private String receipt(String line) throws IOException {
        String c=B12.evaluate(line);
        if("EXIT".equals(c))return "EXIT";
        if(!List.of("4","5","6").contains(c))return "RETRY: use help";
        boolean visible=last!=null && last.equals(service.view(seat,service.data.key(),seat));
        String action=B10.evaluate(Integer.parseInt(c),visible);
        if(!visible || "BLOCKED".equals(action))return "BLOCKED";
        if("LAST".equals(action))return last;
        if(!"CSV".equals(action) && !"TXT".equals(action))return "BLOCKED";
        boolean csv=action.equals("CSV");
        String body=csv?"revision,result\n"+service.current(seat).revision()+","+last+"\n"
                       :"Revision "+service.current(seat).revision()+"\nResult "+last+"\n";
        Files.createDirectories(exports);
        Path path=Files.createTempFile(exports,"receipt-",csv?".csv":".txt");
        Files.writeString(path,body);
        return "SAVED "+path;
    }
    static final String HELP="""
        Teacher console (synthetic data only)
          viewer   Open B11 assessment menu. Enter 1 for All, 0 to return.
          seats    select S01    show    project    summary    feedback
          submit 1 2       approve T01 1       release       edit 27
          claim 18         Compare claimed participation with recorded points.
          view S01         Simulate the requesting seat. Other seats are denied.
          4 save CSV       5 save TXT       6 last released result
          help             0 exit
        """;
}

