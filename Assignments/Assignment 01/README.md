# Assignment 1 - Student Marks Filter

A small Java program that stores student records and uses the functional interfaces from `java.util.function` to filter and display them.

## Files

- `Student.java` - record holding a student's ID, name and marks.
- `Main.java` - builds a list of 11 students and prints the ones who passed.

## What it does

- Keeps the students in an `ArrayList<Student>`.
- `Predicate<Student>` checks whether a student scored 50 or above.
- `Function<Student, String>` converts a student into a formatted display line.
- `Consumer<String>` prints the line to the console.

## Sample output

```
Students who scored 50 or above
-------------------------------
101 - Arun       : 78
103 - Charan     : 91
104 - Divya      : 50
106 - Farhana    : 67
107 - Gokul      : 82
109 - Imran      : 58
110 - Janani     : 95
```

## Requirements

Java 16 or later (records).
