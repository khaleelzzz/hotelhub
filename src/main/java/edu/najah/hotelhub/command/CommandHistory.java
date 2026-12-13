package edu.najah.hotelhub.command;

import edu.najah.hotelhub.audit.AuditLog;
import edu.najah.hotelhub.exception.HotelHubException;
import edu.najah.hotelhub.exception.NothingToUndoException;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * «Invoker»: runs commands and keeps multi-level undo/redo stacks. Every execute, undo, redo and
 * refusal is written to the audit log.
 */
public class CommandHistory {

    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();
    private final AuditLog auditLog;

    public CommandHistory(AuditLog auditLog) {
        this.auditLog = auditLog;
    }

    public void execute(Command command) {
        try {
            command.execute();
        } catch (HotelHubException e) {
            auditLog.record("COMMAND", "REJECTED " + command.description() + ": " + e.getMessage());
            throw e;
        }
        undoStack.push(command);
        redoStack.clear();
        auditLog.record("COMMAND", "EXECUTE " + command.description());
    }

    /** @return description of the undone command */
    public String undo() {
        Command command = undoStack.peek();
        if (command == null) {
            throw new NothingToUndoException("undo");
        }
        try {
            command.undo();
        } catch (HotelHubException e) {
            auditLog.record("COMMAND", "UNDO REFUSED " + command.description() + ": " + e.getMessage());
            throw e;
        }
        undoStack.pop();
        redoStack.push(command);
        auditLog.record("COMMAND", "UNDO " + command.description());
        return command.description();
    }

    /** @return description of the redone command */
    public String redo() {
        Command command = redoStack.peek();
        if (command == null) {
            throw new NothingToUndoException("redo");
        }
        try {
            command.redo();
        } catch (HotelHubException e) {
            auditLog.record("COMMAND", "REDO REFUSED " + command.description() + ": " + e.getMessage());
            throw e;
        }
        redoStack.pop();
        undoStack.push(command);
        auditLog.record("COMMAND", "REDO " + command.description());
        return command.description();
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }
}
