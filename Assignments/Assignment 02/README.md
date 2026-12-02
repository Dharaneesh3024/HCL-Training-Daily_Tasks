# Assignment 2 - Modern Java Student Report

A Java program that uses features from Java 8 to 21 to analyse a list of student marks and print a formatted report.

## Files

- `Student.java` - record holding a student's ID, name and marks.
- `Main.java` - builds the data, runs the analysis and prints the output.

## What it does

- **Streams:** one pipeline counts the passed students (marks of 50 or above), and others find the highest mark and the average mark.
- **Optional:** `findById` returns an `Optional<Student>`, so a search for an ID that does not exist is handled without a null check.
- **Text block:** the summary report is written as a text block and filled in with `formatted(...)`.
- **Switch expression:** `gradeFor` maps marks to a grade (A+, A, B, C, D or F).

## Sample output

```
===== RESULT REPORT =====
Total students : 11
Passed         : 7
Highest mark   : 95
Average mark   : 62.55
=========================

ID    Name        Marks  Grade
101   Arun        78     B
102   Bhavana     45     F
103   Charan      91     A+
...

Charan scored 91 (A+)
No student found with ID 150
```

## Requirements

Java 16 or later (records and text blocks).
