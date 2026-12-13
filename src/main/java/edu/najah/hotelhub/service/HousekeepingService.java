package edu.najah.hotelhub.service;

import edu.najah.hotelhub.model.HousekeepingTask;
import edu.najah.hotelhub.model.Room;
import edu.najah.hotelhub.repository.HousekeepingTaskRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

public class HousekeepingService {

    private final HousekeepingTaskRepository tasks;
    private final RoomService rooms;
    private final Clock clock;

    public HousekeepingService(HousekeepingTaskRepository tasks, RoomService rooms, Clock clock) {
        this.tasks = tasks;
        this.rooms = rooms;
        this.clock = clock;
    }

    public HousekeepingTask createTask(String roomNumber, String bookingId) {
        HousekeepingTask task = new HousekeepingTask(tasks.nextId(), roomNumber, bookingId, LocalDate.now(clock));
        tasks.save(task);
        return task;
    }

    public void removeOpenTask(String bookingId) {
        tasks.findAll().stream()
                .filter(t -> t.isOpen() && t.bookingId().equals(bookingId))
                .forEach(t -> tasks.remove(t.id()));
    }

    public List<HousekeepingTask> allTasks() {
        return tasks.findAll();
    }

    public List<HousekeepingTask> openTasks() {
        return tasks.findAll().stream().filter(HousekeepingTask::isOpen).toList();
    }

    /** Room becomes AVAILABLE and its open task(s) are completed. */
    public void markRoomCleaned(String roomNumber) {
        Room room = rooms.find(roomNumber);
        room.markCleaned();
        openTasks().stream().filter(t -> t.roomNumber().equals(roomNumber)).forEach(HousekeepingTask::complete);
    }
}
