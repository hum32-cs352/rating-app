package collection;

import domain.Student;
import java.util.HashSet;

public class RegisterDemo {
    public static void testSnapshots(Register register) {
        Student[] arrayCopy = register.getAll();
        HashSet<Student> setCopy = register.getStudents();

        System.out.println("original size = " + register.getAll().length);
        System.out.println("Array copy size = " + arrayCopy.length);
        System.out.println("HashSet copy size = " + setCopy.size());

        // change the returned array
        if (arrayCopy.length > 0) {
            arrayCopy[0] = null;
        }

        // change the returned hashset
        setCopy.clear();

        // check the original register is unchanged
        System.out.println("original size after changes = " + register.getAll().length);
    }

    public static void testintegration(Student[] roster) {
        Register register = new Register();
        for (Student s : roster) {
            register.add(s);
        }
        System.out.println("roster size : " + roster.length);
        System.out.println("register size : " + register.getAll().length);
        int count = 0;
        for (Student s : register) {
            count++;
        }
        System.out.println("iterator count: " + count);
    }
}