package edu.najah.hotelhub.repository;

import edu.najah.hotelhub.model.HousekeepingTask;

import java.util.List;

public interface HousekeepingTaskRepository {

    String nextId();

    void save(HousekeepingTask task);

    void remove(String id);

    List<HousekeepingTask> findAll();
}
