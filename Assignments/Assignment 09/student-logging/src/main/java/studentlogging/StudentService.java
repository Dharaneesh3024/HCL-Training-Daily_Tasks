package studentlogging;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentService.class);

    private final Map<Long, Student> students = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong();

    public Student register(StudentRequest request) {
        if (request.email().endsWith("@unreachable.test")) {
            throw new IllegalStateException("Notification service is unavailable");
        }
        Student student = new Student(nextId.incrementAndGet(), request.name(), request.email(), request.marks());
        students.put(student.id(), student);
        log.info("Student registered: id={}", student.id());
        return student;
    }

    public Student find(long id) {
        Student student = students.get(id);
        if (student == null) {
            log.info("Student not found: id={}", id);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found");
        }
        return student;
    }
}
