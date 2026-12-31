package semester;

import java.nio.file.*;
import java.util.*;
import java.io.IOException;

/** Rehearse on real B09 and C04 sources using the very same command handler as RatingApp. */
public final class Scenario {
    private static int passed;
    private static void check(String label,String expected,String actual) {
        if(!expected.equals(actual))
            throw new AssertionError(label+" expected "+expected+" actual "+actual);
        System.out.printf("PASS %02d  %-22s %s%n",++passed,label,actual);
    }
    private static void cmd(Session s,String command,String expected)throws IOException{
        check(command,expected,s.command(command));
    }
    private static void receipt(Session s,String command,String suffix)throws IOException{
        String result=s.command(command);
        if(!result.startsWith("SAVED "))throw new AssertionError(result);
        Path file=Path.of(result.substring(6));
        check("receipt "+suffix,"80/100",file.toString().endsWith(suffix)
            && Files.readString(file).contains("80/100")?"80/100":"BAD EXPORT");
    }
    static void clean(Path folder)throws IOException{
        try(var files=Files.walk(folder)){
            for(Path f:files.sorted(Comparator.reverseOrder()).toList())Files.deleteIfExists(f);
        }
    }
    public static void main(String[] args)throws Exception{
        Path folder=Files.createTempDirectory("rating-demo-");
        try{
            Session s=new Session("alpha",folder);
            Session other=new Session("beta",folder);
            cmd(s,"show","S01 r1 DRAFT total=80");
            cmd(s,"project","84%");
            cmd(s,"view S01","HIDDEN");
            cmd(s,"4","BLOCKED");
            cmd(s,"release","BLOCKED");
            cmd(s,"claim 18","REVIEW:15");
            cmd(s,"submit 1 2","REVIEW");
            cmd(s,"approve S01 1","DENIED");
            cmd(s,"approve T01 1","APPROVED");
            cmd(s,"view S01","HIDDEN");
            cmd(s,"release","RELEASED");
            cmd(s,"view S02","DENY");
            check("cross-class seat","DENY",s.service.view("S01",other.service.data.key(),"S01"));
            cmd(s,"view S01","80/100");
            cmd(s,"summary","count:mean=1:80.0 rank=1");
            cmd(s,"6","80/100");
            receipt(s,"4",".csv"); receipt(s,"5",".txt");
            cmd(s,"edit 31","UNCHANGED");
            cmd(s,"edit 27","DRAFT");
            cmd(s,"show","S01 r2 DRAFT total=83");
            cmd(s,"6","BLOCKED");
            cmd(s,"view S01","HIDDEN");
            cmd(s,"submit 1 2","REVIEW");
            cmd(s,"approve T01 1","STALE");
            cmd(s,"approve T01 2","APPROVED");
            cmd(s,"release","RELEASED");
            cmd(s,"feedback","STAR");
            Session again=new Session("alpha",folder);
            cmd(again,"show","S01 r2 RELEASED total=83");
            cmd(again,"view S01","83/100");
            cmd(again,"select S02","S02 r1 DRAFT total=PENDING");
            cmd(again,"submit 1 2","PENDING");
            cmd(new Session("beta",folder),"show","S01 r1 DRAFT total=PENDING");
            System.out.println("SCENARIO PASS "+passed+" | FAIL 0");
        }finally{clean(folder);}
    }
}

