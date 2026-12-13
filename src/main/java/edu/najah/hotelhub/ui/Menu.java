package edu.najah.hotelhub.ui;

import edu.najah.hotelhub.exception.HotelHubException;

import java.util.List;

/** Runs a numbered menu until the user picks 0. Business errors are shown, never crash the app. */
public class Menu {

    private final String title;
    private final List<MenuAction> actions;
    private final ConsoleIO io;

    public Menu(String title, List<MenuAction> actions, ConsoleIO io) {
        this.title = title;
        this.actions = List.copyOf(actions);
        this.io = io;
    }

    public void run() {
        while (true) {
            io.println("");
            io.println("=== " + title + " ===");
            for (int i = 0; i < actions.size(); i++) {
                io.println(String.format("%2d. %s", i + 1, actions.get(i).label()));
            }
            io.println(" 0. Back / Exit");
            int choice = io.askInt("Choose");
            if (choice == 0) {
                return;
            }
            if (choice < 1 || choice > actions.size()) {
                io.error("No such option");
                continue;
            }
            try {
                actions.get(choice - 1).action().run();
            } catch (HotelHubException | IllegalArgumentException e) {
                io.error(e.getMessage());
            }
        }
    }
}
