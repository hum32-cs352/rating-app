package semester;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.nio.charset.StandardCharsets;

/** The real B11 controller must consume only its own commands and return control. */
public final class MenuChecks {
    public static void main(String[] args)throws Exception{
        Path dir=Files.createTempDirectory("rating-menu-");
        try{
            Session s=new Session("alpha",dir);
            String input=String.join("\n","viewer","1","0","show","submit 1 2","approve T01 1",
                "release","view S01","edit 27","viewer","1","0","show","0")+"\n";
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();
            PrintStream original=System.out;
            try(PrintStream out=new PrintStream(bytes,true,StandardCharsets.UTF_8)){
                // Some B08 implementations display the report directly on System.out.
                System.setOut(out);
                try { RatingApp.run(s,new Scanner(input),out); }
                finally { System.setOut(original); }
            }
            String output=bytes.toString(StandardCharsets.UTF_8);
            System.out.println(output);
            int after=output.indexOf("Teacher console");
            int done=0;
            for(String item:List.of("Demo, Kim","24","BACK TO RESULTS","S01 r1 DRAFT total=80",
                    "APPROVED","RELEASED","80/100","Demo, Kim","27","BACK TO RESULTS","S01 r2 DRAFT total=83")){
                int index=output.indexOf(item,after);
                if(index<0)throw new AssertionError("Not found in order: "+item);
                after=index+item.length();done++;
            }
            System.out.println("MENU PASS "+done+" | FAIL 0");
        }finally{Scenario.clean(dir);}
    }
}

