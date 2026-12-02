import java.util.List;
import java.util.Optional;

public class Main {

    static String gradeFor(int marks) {
        return switch (marks / 10) {
            case 10, 9 -> "A+";
            case 8 -> "A";
            case 7 -> "B";
            case 6 -> "C";
            case 5 -> "D";
            default -> "F";
        };
    }

    static Optional<Student> findById(List<Student> students, int id) {
        return students.stream()
                .filter(s -> s.id() == id)
                .findFirst();
    }

    public static void main(String[] args) {
        List<Student> students = List.of(
                new Student(101, "Arun", 78),
                new Student(102, "Bhavana", 45),
                new Student(103, "Charan", 91),
                new Student(104, "Divya", 50),
                new Student(105, "Eswar", 33),
                new Student(106, "Farhana", 67),
                new Student(107, "Gokul", 82),
                new Student(108, "Harini", 49),
                new Student(109, "Imran", 58),
                new Student(110, "Janani", 95),
                new Student(111, "Karthik", 40));

        long passed = students.stream()
                .filter(s -> s.marks() >= 50)
                .count();

        int highest = students.stream()
                .mapToInt(Student::marks)
                .max()
                .orElse(0);

        double average = students.stream()
                .mapToInt(Student::marks)
                .average()
                .orElse(0.0);

        String report = """
                ===== RESULT REPORT =====
                Total students : %d
                Passed         : %d
                Highest mark   : %d
                Average mark   : %.2f
                =========================
                """.formatted(students.size(), passed, highest, average);
        System.out.print(report);

        System.out.println();
        System.out.println("ID    Name        Marks  Grade");
        students.forEach(s -> System.out.printf("%-5d %-11s %-6d %s%n",
                s.id(), s.name(), s.marks(), gradeFor(s.marks())));

        System.out.println();
        int[] searchIds = {103, 150};
        for (int id : searchIds) {
            String result = findById(students, id)
                    .map(s -> s.name() + " scored " + s.marks() + " (" + gradeFor(s.marks()) + ")")
                    .orElse("No student found with ID " + id);
            System.out.println(result);
        }
    }
}
