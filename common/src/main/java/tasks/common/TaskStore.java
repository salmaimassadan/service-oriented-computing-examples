package tasks.common;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/** In-memory storage. Each server has its own copy, reset on restart. */
public class TaskStore {
    private final Map<Integer, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicInteger nextId = new AtomicInteger(43);

    public TaskStore() {
        tasks.put(42, new Task(42, "Prepare Service Computing report", false, "Meron"));
    }

    public Optional<Task> find(int id) {
        return Optional.ofNullable(tasks.get(id));
    }

    public Task create(String title, boolean completed, String owner) {
        Task task = new Task(nextId.getAndIncrement(), title, completed, owner);
        tasks.put(task.id(), task);
        return task;
    }
}
