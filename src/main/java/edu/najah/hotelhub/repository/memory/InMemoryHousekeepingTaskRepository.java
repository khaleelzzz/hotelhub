package edu.najah.hotelhub.repository.memory;

import edu.najah.hotelhub.model.HousekeepingTask;
import edu.najah.hotelhub.repository.HousekeepingTaskRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InMemoryHousekeepingTaskRepository implements HousekeepingTaskRepository {

    private final Map<String, HousekeepingTask> tasks = new LinkedHashMap<>();
    private int sequence;

    @Override
    public String nextId() {
        return String.format("T-%03d", ++sequence);
    }

    @Override
    public void save(HousekeepingTask task) {
        tasks.put(task.id(), task);
    }

    @Override
    public void remove(String id) {
        tasks.remove(id);
    }

    @Override
    public List<HousekeepingTask> findAll() {
        return List.copyOf(tasks.values());
    }
}
