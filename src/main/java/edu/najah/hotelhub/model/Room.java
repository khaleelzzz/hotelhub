package edu.najah.hotelhub.model;

import edu.najah.hotelhub.exception.InvalidRoomStatusException;
import edu.najah.hotelhub.exception.RoomNotReadyException;
import edu.najah.hotelhub.exception.RoomUnderMaintenanceException;

import java.util.Objects;

/** A hotel room. Subclasses define their own charges (no type checks anywhere). */
public abstract class Room {

    private final String number;
    private RoomStatus status;

    protected Room(String number, RoomStatus status) {
        this.number = Objects.requireNonNull(number, "number");
        this.status = Objects.requireNonNull(status, "status");
    }

    public String number() {
        return number;
    }

    public RoomStatus status() {
        return status;
    }

    /** Short type name, e.g. "Single". */
    public abstract String typeName();

    /** Room charges for a stay (room rate + included services such as breakfast). */
    public abstract Money chargesFor(int nights);

    public void ensureBookable() {
        if (!status.isBookable()) {
            throw new RoomUnderMaintenanceException(number);
        }
    }

    /** Guest checks in. A dirty room must be cleaned first. */
    public void occupy() {
        if (!status.isReadyForCheckIn()) {
            throw new RoomNotReadyException("Room " + number + " is " + status
                    + " and cannot be checked into" + (status == RoomStatus.DIRTY ? " until it is cleaned" : ""));
        }
        status = RoomStatus.OCCUPIED;
    }

    /** Guest checks out: the room needs cleaning. */
    public void vacate() {
        requireStatus(RoomStatus.OCCUPIED, "check out of");
        status = RoomStatus.DIRTY;
    }

    public void markCleaned() {
        requireStatus(RoomStatus.DIRTY, "clean");
        status = RoomStatus.AVAILABLE;
    }

    public void startMaintenance() {
        if (status == RoomStatus.OCCUPIED) {
            throw new InvalidRoomStatusException("Room " + number + " is occupied; maintenance must wait");
        }
        status = RoomStatus.MAINTENANCE;
    }

    public void endMaintenance() {
        requireStatus(RoomStatus.MAINTENANCE, "end maintenance of");
        status = RoomStatus.AVAILABLE;
    }

    /** Used only by undo to put the room back exactly as it was. */
    public void restoreStatus(RoomStatus previous) {
        status = Objects.requireNonNull(previous);
    }

    private void requireStatus(RoomStatus expected, String action) {
        if (status != expected) {
            throw new InvalidRoomStatusException("Cannot " + action + " room " + number + ": it is " + status);
        }
    }

    @Override
    public String toString() {
        return String.format("%-4s %-7s %s", number, typeName(), status);
    }
}
