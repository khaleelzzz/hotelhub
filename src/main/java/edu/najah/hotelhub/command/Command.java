package edu.najah.hotelhub.command;

/** «Command»: a receptionist action that can be undone and redone. */
public interface Command {

    void execute();

    void undo();

    /** By default redo simply runs the action again. */
    default void redo() {
        execute();
    }

    String description();
}
