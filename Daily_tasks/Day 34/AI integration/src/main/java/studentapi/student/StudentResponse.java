package studentapi.student;

public record StudentResponse(Long id, String name, String email, Integer marks) {

    static StudentResponse from(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getMarks());
    }
}
