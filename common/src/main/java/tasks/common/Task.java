package tasks.common;

/** A task, shared by the four examples. */
public record Task(int id, String title, boolean completed, String owner) {
}
