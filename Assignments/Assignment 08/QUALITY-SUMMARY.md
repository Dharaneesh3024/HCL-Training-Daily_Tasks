# Assignment 8 - Defect and Quality Summary

## Scope

Backend for a small student marks service: grade calculator, student service, in-memory repository and a REST controller (`/api/students`). Spring Boot 3.3, Java 21, JUnit 5 and Mockito.

## Tests

| Test class | Type | What it covers |
|------------|------|----------------|
| `GradeCalculatorTest` | Parameterized unit test | Grade and pass decision at marks 0, 49, 50, 74, 75 and 100; rejection of -1, 101 and the integer limits |
| `StudentServiceTest` | Unit test with Mockito | Repository mocked; verifies `save` arguments with a captor, `never()` and `verifyNoInteractions` on invalid input, not-found handling, pass filter and average |
| `InMemoryStudentRepositoryTest` | Unit test | Id assignment, keeping a supplied id, lookup of unknown id, ordering of `findAll` |
| `StudentControllerTest` | `@WebMvcTest` with MockMvc | Status codes, JSON bodies and `Location` header for GET and POST; 400 for blank name, marks above 100 and missing marks; 404 for unknown id |
| `StudentApiIntegrationTest` | `@SpringBootTest` with MockMvc | Full stack with the real service and repository: create, fetch from the `Location` header, 404 and 400 |

## Reports produced by the build

| Report | Location |
|--------|----------|
| Test results (XML and text) | `target/surefire-reports/` |
| Test results (HTML) | `target/site/surefire-report.html` |
| Coverage (HTML) | `target/site/jacoco/index.html` |
| Coverage (CSV and XML) | `target/site/jacoco/jacoco.csv`, `jacoco.xml` |
| Static analysis (PMD) | `target/site/pmd.html`, `target/pmd.xml` |

## What the coverage report shows

JaCoCo records which bytecode instructions, lines and branches ran while the tests executed.

- It shows which parts of the code the tests never reach. A red line or a half-covered branch in `GradeCalculator` or `GlobalExceptionHandler` points straight at a missing test.
- Branch coverage is the more useful number here. The `if` checks in `gradeFor` and `register` have several outcomes, and every one of them has to be run for the branch figure to be complete.
- It gives a quick, objective way to compare the code before and after new tests are added.
- `StudentQualityApplication.main` is not expected to be covered, because the Spring tests start the context directly and never call `main`.

## What the coverage report does not prove

- **That the assertions are right.** A test with no assertion still marks every line it runs as covered. Coverage says the code ran, not that it produced the correct result.
- **That the code is free of bugs.** Code can be 100% covered and still wrong for inputs that were never tried, for example a grade boundary that is off by one.
- **That the requirements are met.** Coverage measures the code that exists. It cannot show a feature or a validation rule that was never written.
- **That the pieces work together or under load.** Mocked tests skip the real repository, and nothing here covers concurrent requests, a real database or a deployed environment.
- **That the tests are good.** A high percentage can come from many shallow tests. The boundary tests and the `verify(..., never())` checks are what give the suite its value, and the percentage cannot measure that.

## Findings and severity

These come from reading the code and the tests. They are not output from the PMD scan.

| # | Severity | Finding | Location |
|---|----------|---------|----------|
| 1 | Medium | `GET /api/students` returns every student with no paging, which becomes a problem as the data grows | `StudentController.list` |
| 2 | Medium | Students are stored in memory only, so all data is lost when the application restarts | `InMemoryStudentRepository` |
| 3 | Low | The 0 to 100 range check is written twice, in `gradeFor` and in `isPass`, so a change to the range has to be made in both places | `GradeCalculator` |
| 4 | Low | The 100-character name limit is enforced only on the request DTO, so the service accepts longer names when called directly | `StudentRequest`, `StudentService.register` |
| 5 | Low | Two students with the same name are accepted and there is no way to update or delete a student | `StudentService` |
| 6 | Info | `@MockBean` is deprecated from Spring Boot 3.4 and should become `@MockitoBean` on upgrade | `StudentControllerTest` |

No functional defects were found in the grade, repository or service logic. A direct run of those classes gave the expected result at all six boundary marks (0, 49, 50, 74, 75, 100) and for the not-found and blank-name cases.

## Severity scale used

| Level | Meaning |
|-------|---------|
| High | Wrong results, data loss or a security problem in normal use |
| Medium | Works now but will cause problems as the data or usage grows |
| Low | Maintainability or minor robustness issue |
| Info | Observation or upgrade note |
