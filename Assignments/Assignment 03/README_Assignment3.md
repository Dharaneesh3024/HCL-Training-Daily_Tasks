# Student Record Application

A small Java and Maven project that keeps student records (ID, name and marks) and reports which students have passed. The repository was also used to practise a basic Git workflow: branching, merging, resolving a merge conflict and working with a remote.

## Features

- Add students and list them
- Show students who have passed
- Find a student by ID, returning an `Optional` so a missing student is handled safely

## Project structure

```
student-record-app/
├── src/main/java/studentrecord/
│   ├── App.java
│   ├── Student.java
│   └── StudentService.java
├── .gitignore
├── merge-conflict.md
├── pom.xml
└── README.md
```

- `Student.java` - record with ID, name and marks.
- `StudentService.java` - stores students and provides add, list, pass filter and find-by-ID.
- `App.java` - sample program that uses the service.
- `merge-conflict.md` - notes on the merge conflict and how it was resolved.

## Branches

| Branch | Purpose |
|--------|---------|
| `main` | Stable code |
| `feature/find-by-id` | Adds the find-by-ID feature, merged into `main` |
| `pass-mark-40` | Changes the pass mark to 40 |
| `pass-mark-45` | Changes the pass mark to 45, which conflicted with `pass-mark-40` |

## Pass mark

A student passes with a mark of 45 or above. The value is defined by `PASS_MARK` in `StudentService.java` and was settled after resolving the conflict between the two pass-mark branches.

## Requirements

Java 21 and Maven.
