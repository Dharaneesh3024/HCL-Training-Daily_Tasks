import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class Main {

    public static void main(String[] args) {
        List<Student> students = new ArrayList<>();
        students.add(new Student(101, "Arun", 78));
        students.add(new Student(102, "Bhavana", 45));
        students.add(new Student(103, "Charan", 91));
        students.add(new Student(104, "Divya", 50));
        students.add(new Student(105, "Eswar", 33));
        students.add(new Student(106, "Farhana", 67));
        students.add(new Student(107, "Gokul", 82));
        students.add(new Student(108, "Harini", 49));
        students.add(new Student(109, "Imran", 58));
        students.add(new Student(110, "Janani", 95));
        students.add(new Student(111, "Karthik", 40));

        Predicate<Student> hasPassed = s -> s.marks() >= 50;
        Function<Student, String> toDisplay =
                s -> String.format("%d - %-10s : %d", s.id(), s.name(), s.marks());
        Consumer<String> printer = System.out::println;

        System.out.println("Students who scored 50 or above");
        System.out.println("-------------------------------");
        for (Student s : students) {
            if (hasPassed.test(s)) {
                printer.accept(toDisplay.apply(s));
            }
        }
    }
}
