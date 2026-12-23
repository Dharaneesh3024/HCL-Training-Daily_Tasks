# AI-USAGE.md

## Day 34 - AI Integration (Spring Boot)

### Module generated

Student CRUD module (id, name, email, marks) for a Spring Boot 3 / Java 21 project with H2.

### Prompt

```
Create a complete CRUD module for a Student (id, name, email, marks) in Spring Boot.
Include the entity, repository, service and REST controller.
```

### Review checklist used

| Area | Check |
|------|-------|
| REST | Nouns in URLs, HTTP verbs carry the action |
| REST | Correct status codes (201 + Location, 204, 404, 409) |
| REST | DTOs in and out, entities never exposed |
| REST | Collections are paginated |
| Validation | `@Valid` on request bodies with constraints on the DTO |
| Spring | Constructor injection instead of field injection |
| Spring | `@Transactional` on service methods |
| Errors | Missing data and bad input return proper error responses |

### Issues found and fixed

| # | Category | Problem in generated code | Fix |
|---|----------|---------------------------|-----|
| 1 | Entity exposed | Controller took and returned the `Student` entity directly | Added `StudentRequest` and `StudentResponse` records, entity is mapped in the service |
| 2 | Verbs in URLs | `/students/create`, `/students/getAll`, `/students/get/{id}`, `/students/update/{id}`, `/students/delete/{id}` | Single resource path `/api/students` and `/api/students/{id}` using POST, GET, PUT, DELETE |
| 3 | Wrong status code | Create returned 200 | Returns 201 Created with a `Location` header |
| 4 | Wrong status code | Delete returned 200 with the text "Student deleted" | Returns 204 No Content |
| 5 | Missing validation | No `@Valid` and no constraints, so blank names, bad emails and marks of -5 or 500 were accepted | `@Valid` on the controller and `@NotBlank`, `@Email`, `@Min(0)`, `@Max(100)` on `StudentRequest`; 400 response lists the failing fields |
| 6 | Field injection | `@Autowired` on private fields in the controller and service | Constructor injection with final fields |
| 7 | No pagination | `findAll()` returned a `List<Student>` | `Pageable` with a default size of 10, returned as `PagedModel` |
| 8 | Missing @Transactional | No transaction handling in the service | `@Transactional` on writes, `@Transactional(readOnly = true)` on reads |
| 9 | Not found handling | `findById(...).orElse(null)` returned null with status 200 | `StudentNotFoundException` mapped to 404 by a `@RestControllerAdvice` |
| 10 | Duplicate data | Saving a second student with the same email ended in a 500 from the database | Email check in the service, `DuplicateEmailException` mapped to 409 |

### Before and after

**Issues 1, 2, 3, 4, 6 - controller**

Generated:

```java
@RestController
@RequestMapping("/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @PostMapping("/create")
    public Student createStudent(@RequestBody Student student) {
        return studentService.save(student);
    }

    @GetMapping("/getAll")
    public List<Student> getAllStudents() {
        return studentService.findAll();
    }

    @DeleteMapping("/delete/{id}")
    public String deleteStudent(@PathVariable Long id) {
        studentService.deleteById(id);
        return "Student deleted";
    }
}
```

Fixed:

```java
@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest request) {
        StudentResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public PagedModel<StudentResponse> list(@PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return new PagedModel<>(service.list(pageable));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
```

**Issues 5 - validation**

Generated: the entity was bound straight from the request body with no constraints.

Fixed:

```java
public record StudentRequest(
        @NotBlank(message = "name is required")
        @Size(max = 100, message = "name must be at most 100 characters")
        String name,

        @NotBlank(message = "email is required")
        @Email(message = "email must be a valid address")
        String email,

        @NotNull(message = "marks is required")
        @Min(value = 0, message = "marks cannot be negative")
        @Max(value = 100, message = "marks cannot be more than 100")
        Integer marks) {
}
```

**Issues 6, 8, 9, 10 - service**

Generated:

```java
@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    public Student save(Student student) {
        return studentRepository.save(student);
    }

    public Student findById(Long id) {
        return studentRepository.findById(id).orElse(null);
    }
}
```

Fixed:

```java
@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public StudentResponse create(StudentRequest request) {
        if (repository.existsByEmail(request.email())) {
            throw new DuplicateEmailException(request.email());
        }
        Student saved = repository.save(
                new Student(request.name(), request.email(), request.marks()));
        return StudentResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public StudentResponse getById(Long id) {
        return StudentResponse.from(find(id));
    }

    private Student find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }
}
```

### Result

10 violations found and 10 fixed (requirement: at least 5).

### Notes on using AI for this

- The generated code compiled and looked reasonable, but it only covered the happy path. Every problem above showed up only when checking it against the list.
- The entity-as-response and missing-validation problems are the most serious ones because they leak the data model and let bad data into the database.
- The generated code is a starting point that needs a review pass, not a finished module.
