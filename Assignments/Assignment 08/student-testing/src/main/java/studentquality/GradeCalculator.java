package studentquality;

import org.springframework.stereotype.Component;

@Component
public class GradeCalculator {

    public static final int PASS_MARK = 50;
    public static final int DISTINCTION_MARK = 75;

    public String gradeFor(int marks) {
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100 but was " + marks);
        }
        if (marks >= DISTINCTION_MARK) {
            return "A";
        }
        if (marks >= PASS_MARK) {
            return "B";
        }
        return "F";
    }

    public boolean isPass(int marks) {
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100 but was " + marks);
        }
        return marks >= PASS_MARK;
    }
}
