package edu.najah.hotelhub.ui;

import java.io.PrintStream;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/** Small wrapper over the console so menus stay readable. */
public class ConsoleIO {

    private final Scanner in;
    private final PrintStream out;

    public ConsoleIO(Scanner in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    public PrintStream out() {
        return out;
    }

    public void println(Object text) {
        out.println(text);
    }

    public String ask(String prompt) {
        out.print(prompt + ": ");
        return in.hasNextLine() ? in.nextLine().trim() : "0";
    }

    public boolean confirm(String prompt) {
        return ask(prompt + " (y/n)").toLowerCase().startsWith("y");
    }

    public int askInt(String prompt) {
        while (true) {
            String raw = ask(prompt);
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException e) {
                out.println("  Please enter a number.");
            }
        }
    }

    public LocalDate askDate(String prompt) {
        while (true) {
            String raw = ask(prompt + " (yyyy-mm-dd)");
            try {
                return LocalDate.parse(raw);
            } catch (DateTimeParseException e) {
                out.println("  Please enter a date like 2027-03-10.");
            }
        }
    }

    public void success(String text) {
        out.println("  OK: " + text);
    }

    public void error(String text) {
        out.println("  ERROR: " + text);
    }
}
