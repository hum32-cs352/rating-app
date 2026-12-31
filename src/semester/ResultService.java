package semester;

import semester.data.*;
import semester.rules.*;
import semester.store.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

/** One course per session. Classroom identity strings are simulated, not a login system. */
public final class ResultService {
    public final CourseData data;
    private final ResultStore store;
    private final Map<String,Snapshot> active = new LinkedHashMap<>();

    public ResultService(CourseData data, Path folder) throws IOException {
        this.data=data;
        store=new ResultStore(folder);
        CourseKey k=data.key();
        for(String seat:data.seats()){
            Marks m=data.marks(seat);
            // A changed import cannot inherit an approval for another set of marks.
            String id=List.of(k.course(),k.academicYear(),""+k.studyYear(),""+k.semester(),
                    k.section(), data.name(seat), m.toString()).stream()
                    .map(x->x.length()+":"+x).collect(Collectors.joining());
            Snapshot initial=new Snapshot(id,seat,1,m.exam(),"DRAFT","");
            active.put(seat,store.load(id,seat).orElse(initial));
        }
    }
    public Snapshot current(String seat) {
        Snapshot s=active.get(seat);
        if(s==null)throw new IllegalArgumentException("Unknown seat");
        return s;
    }
    /** This CSV stores earned points. Absence, if recorded, is a separate domain input. */
    public String total(String seat) {
        Marks m=data.marks(seat);
        Integer ex=current(seat).exam();
        Integer[] values={m.mid(),m.project(),ex,m.participation()};
        int[] caps={25,25,30,20};
        for (int i=0;i<4;i++) {
            String test=A04.evaluate(values[i],caps[i]);
            if(!"VALID".equals(test)&&!"PENDING".equals(test))return "INVALID";
        }
        String mid=C08.evaluate(true,m.mid());
        String part=A08.evaluate(true,m.participation());
        if("INVALID".equals(mid)||"INVALID".equals(part)) return "INVALID";
        return A03.evaluate(points(mid),m.project(),ex,points(part));
    }
    private static Integer points(String s) {
        if("PENDING".equals(s))return null;
        return Integer.valueOf(s);
    }
    private static boolean numeric(String s){return s!=null && s.matches("[0-9]{1,3}") && Integer.parseInt(s)<=100;}
    public String project(String seat) {
        Integer p=data.marks(seat).project();
        String percent=C01.evaluate(p,25);
        if(!percent.endsWith("%"))return percent;
        return "MATCH".equals(C10.evaluate(p,25,Integer.parseInt(percent.substring(0,percent.length()-1))))
                ?percent:"MISMATCH";
    }
    private String persist(Snapshot s)throws IOException {
        store.save(s);  // Never announce or apply a change before persistence succeeds.
        active.put(s.seat(),s);return s.state();
    }
    public String submit(String seat,int... weeks)throws IOException {
        Snapshot s=current(seat);
        String score=total(seat);
        if(!numeric(score))return score;
        if(!project(seat).endsWith("%"))return "MISMATCH";
        String work=C05.evaluate(weeks,2);
        if(!"COMPLETE".equals(work))return work;
        if(!"REVIEW".equals(C03.evaluate(s.state(),"SUBMIT",false)))return "BLOCKED";
        return persist(new Snapshot(s.classId(),seat,s.revision(),s.exam(),"REVIEW",""));
    }
    public String approve(String seat,String reviewer,int seen)throws IOException {
        Snapshot s=current(seat);
        String result=A07.evaluate(seat,reviewer,"TEACHER",s.revision(),seen);
        if(!"VERIFIED".equals(result))return result;
        if(!"APPROVED".equals(C03.evaluate(s.state(),"APPROVE",true)))return "BLOCKED";
        return persist(new Snapshot(s.classId(),seat,s.revision(),s.exam(),"APPROVED",reviewer));
    }
    public String release(String seat)throws IOException {
        Snapshot s=current(seat);
        boolean reviewed=!s.reviewer().isBlank() && !s.reviewer().equals(seat);
        if(!numeric(total(seat))||!"RELEASED".equals(C03.evaluate(s.state(),"RELEASE",reviewed)))return "BLOCKED";
        return persist(new Snapshot(s.classId(),seat,s.revision(),s.exam(),"RELEASED",s.reviewer()));
    }
    public String edit(String seat,Integer exam)throws IOException {
        Snapshot s=current(seat);
        if(s.exam()==null || !"DRAFT".equals(C03.evaluate(s.state(),"EDIT",false)))return "BLOCKED";
        String value=B07.evaluate(s.exam(),exam,30);
        if(!numeric(value) || value.equals(s.exam().toString())) return "UNCHANGED";
        int e=Integer.parseInt(value);
        if(exam==null||e!=exam||e>30)return "BLOCKED";
        return persist(new Snapshot(s.classId(),seat,s.revision()+1,e,"DRAFT",""));
    }
    public String claim(String seat,int proposed) {
        Integer teacher=data.marks(seat).participation();
        return teacher==null?"PENDING":A09.evaluate(teacher,proposed);
    }
    public String view(String seat,CourseKey from,String requestingSeat) {
        Snapshot s=current(seat);
        if(!data.key().equals(from)||!seat.equals(requestingSeat))return "DENY";
        String score=total(seat);
        String show=A05.evaluate(s.state(),numeric(score)?Integer.valueOf(score):null);
        boolean allowed="ALLOW".equals(B06.evaluate(seat,requestingSeat,s.state()));
        if(!allowed || !"RELEASED".equals(s.state()))return "HIDDEN";
        return show;
    }
    public String feedback(String seat){
        if(!"RELEASED".equals(current(seat).state()))return "HIDDEN";
        return A10.evaluate(Integer.parseInt(total(seat)),80);
    }
    public String summary(String seat){
        current(seat);
        Integer[] released=new Integer[active.size()];int i=0;
        for(Snapshot s:active.values()){
            if("RELEASED".equals(s.state()))released[i]=Integer.valueOf(total(s.seat()));
            i++;
        }
        return "count:mean="+C02.evaluate(released)+" rank="+B04.evaluate(released,data.seats().indexOf(seat));
    }
}

