package studentquality;

public record StudentResponse(Long id, String name, int marks, String grade) {

    static StudentResponse from(Student student) {
        return new StudentResponse(student.id(), student.name(), student.marks(), student.grade());
    }
}
