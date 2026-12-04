# Assignment 3 - Git Fundamentals and Collaboration

**Repository URL:** https://github.com/Dharaneesh3024/student-record-app

This assignment uses a student record application (Java and Maven) to practise the basic Git workflow: creating a repository, working with branches, merging, resolving a merge conflict, and using a remote repository.

## Application

The project stores student records (ID, name and marks), lists them, shows the students who passed, and finds a student by ID.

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

## Tasks

### 1. Repository and README

A Git repository was created for the application with `main` as the default branch. The first commit adds the project `README.md`.

### 2. Feature branch and merge

The branch `feature/find-by-id` was created from `main`. It adds a `findById` method to `StudentService` that returns an `Optional<Student>`. The change was committed on the branch and merged into `main` using `git merge --no-ff`, which keeps the merge visible in the history.

### 3. Merge conflict

Two branches were created from the same commit on `main`:

| Branch | Change |
|--------|--------|
| `pass-mark-40` | `PASS_MARK` changed from 50 to 40 |
| `pass-mark-45` | `PASS_MARK` changed from 50 to 45 |

`pass-mark-40` merged cleanly. Merging `pass-mark-45` afterwards produced a conflict on the `PASS_MARK` line in `StudentService.java`. The conflict markers were removed by keeping the value 45, the file was staged with `git add`, and the merge was completed with a commit. The full explanation is in `merge-conflict.md`.

### 4. .gitignore

The `.gitignore` is set up for a Java/Maven project. It excludes the `target/` build folder, compiled `.class` files, `.jar` files, log files, IDE files and folders (IntelliJ, VS Code, Eclipse) and operating system files such as `.DS_Store`.

### 5. Remote repository

The local repository was connected to the GitHub repository above as `origin`. The `main` branch and the other branches were pushed to it. A change made on the remote side was then brought into the local repository with `git pull`.

## Branches

| Branch | Purpose |
|--------|---------|
| `main` | Stable code |
| `feature/find-by-id` | Find-by-ID feature |
| `pass-mark-40` | Pass mark set to 40 |
| `pass-mark-45` | Pass mark set to 45 (conflicting change) |

## Submission contents

- Repository URL: https://github.com/Dharaneesh3024/student-record-app
- Commit history: `commit-history.txt`
- Terminal output and screenshots of the branch, merge, conflict, push and pull steps
