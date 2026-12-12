package com.dharan.aivalidation;

import com.dharan.aivalidation.check.Check;
import com.dharan.aivalidation.check.Describe;
import com.dharan.aivalidation.data.TestBookings;
import com.dharan.aivalidation.drafts.DraftReports;
import com.dharan.aivalidation.model.Booking;
import com.dharan.aivalidation.reports.BookingReports;
import java.util.List;
import java.util.function.Supplier;

public class Main {

    public static void main(String[] args) {
        List<Booking> data = TestBookings.all();
        List<Check> checks = List.of(
                new Check("S1 Revenue per branch, cancelled excluded, highest first",
                        "Coimbatore=30200, Chennai=20200, Madurai=13600",
                        () -> Describe.money(DraftReports.revenueByBranch(data)),
                        () -> Describe.money(BookingReports.revenueByBranch(data))),
                new Check("S2 Top 3 customers by spend, cancelled excluded",
                        "Meena, Divya, Sneha",
                        () -> Describe.names(DraftReports.topCustomers(data, 3)),
                        () -> Describe.names(BookingReports.topCustomers(data, 3))),
                new Check("S3 Average rental days per category, completed only",
                        "Hatchback=3.3, SUV=3.5, Sedan=3.0",
                        () -> Describe.decimals(DraftReports.averageDaysByCategory(data)),
                        () -> Describe.decimals(BookingReports.averageDaysByCategory(data))));

        int failedCorrected = 0;
        for (Check check : checks) {
            System.out.println(check.requirement());
            System.out.println("  expected  : " + check.expected());
            String draft = run(check.draft());
            System.out.println("  AI draft  : " + verdict(check.expected(), draft) + "  " + draft);
            String corrected = run(check.corrected());
            String result = verdict(check.expected(), corrected);
            System.out.println("  corrected : " + result + "  " + corrected);
            System.out.println();
            if (!result.equals("PASS")) {
                failedCorrected++;
            }
        }
        System.out.println(failedCorrected == 0 ? "All corrected pipelines match the known answers"
                : failedCorrected + " corrected pipeline(s) do not match");
        if (failedCorrected > 0) {
            System.exit(1);
        }
    }

    private static String run(Supplier<String> pipeline) {
        try {
            return pipeline.get();
        } catch (RuntimeException e) {
            return e.getClass().getSimpleName() + ": " + e.getMessage();
        }
    }

    private static String verdict(String expected, String actual) {
        return expected.equals(actual) ? "PASS" : "FAIL";
    }
}
