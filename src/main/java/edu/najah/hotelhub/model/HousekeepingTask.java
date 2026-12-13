package edu.najah.hotelhub.model;

import java.time.LocalDate;
import java.util.Objects;

/** Cleaning task created when a guest checks out. */
public class HousekeepingTask {

    private final String id;
    private final String roomNumber;
    private final String bookingId;
    private final LocalDate createdOn;
    private TaskStatus status = TaskStatus.OPEN;

    public HousekeepingTask(String id, String roomNumber, String bookingId, LocalDate createdOn) {
        this.id = Objects.requireNonNull(id);
        this.roomNumber = Objects.requireNonNull(roomNumber);
        this.bookingId = Objects.requireNonNull(bookingId);
        this.createdOn = Objects.requireNonNull(createdOn);
    }

    public String id() {
        return id;
    }

    public String roomNumber() {
        return roomNumber;
    }

    public String bookingId() {
        return bookingId;
    }

    public LocalDate createdOn() {
        return createdOn;
    }

    public TaskStatus status() {
        return status;
    }

    public boolean isOpen() {
        return status == TaskStatus.OPEN;
    }

    public void complete() {
        status = TaskStatus.COMPLETED;
    }

    @Override
    public String toString() {
        return id + " clean room " + roomNumber + " (booking " + bookingId + ", " + createdOn + ") " + status;
    }
}
