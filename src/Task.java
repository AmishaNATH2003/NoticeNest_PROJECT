import java.time.LocalDate;
import java.util.Objects;

public record Task(long id, String name, Priority priority, LocalDate due, boolean completed) {
    public enum Priority { HIGH, MEDIUM, LOW }

    public Task {
        name = name.strip();
        if (name.isEmpty() || name.length() > 200) {
            throw new IllegalArgumentException("Use a task name between 1 and 200 characters.");
        }
        Objects.requireNonNull(priority);
    }

    public boolean overdue(LocalDate today) {
        return !completed && due != null && due.isBefore(today);
    }

    public Task complete() {
        return new Task(id, name, priority, due, true);
    }
}
