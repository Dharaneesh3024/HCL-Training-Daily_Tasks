package com.dharan.rental.ui;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class InputHelper {

    private final Scanner scanner;
    private final PrintStream out;

    public InputHelper(Scanner scanner, PrintStream out) {
        this.scanner = scanner;
        this.out = out;
    }

    public String text(String label) {
        out.print(label + ": ");
        if (!scanner.hasNextLine()) {
            throw new NoSuchElementException("Input closed");
        }
        return scanner.nextLine().trim();
    }

    public int number(String label) {
        return Integer.parseInt(text(label));
    }

    public BigDecimal amount(String label) {
        return new BigDecimal(text(label));
    }

    public LocalDate date(String label) {
        return LocalDate.parse(text(label + " (yyyy-mm-dd)"));
    }

    public boolean yes(String label) {
        return text(label + " (y/n)").equalsIgnoreCase("y");
    }
}
