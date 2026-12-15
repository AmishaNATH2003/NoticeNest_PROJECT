import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

public final class TaskService {
    private final TaskDao dao;

    public TaskService(TaskDao dao) {
        this.dao = dao;
    }

    public Task find(long id) throws IOException, SQLException {
        return dao.all().stream().filter(t -> t.id() == id).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No task with ID " + id));
    }

    public List<Task> list(String keyword, String status, String sort) throws IOException, SQLException {
        LocalDate today = LocalDate.now();
        String query = keyword.toLowerCase(Locale.ROOT);
        Comparator<Task> order = switch (sort) {
            case "priority" -> Comparator.comparing(Task::priority);
            case "due" -> Comparator.comparing(Task::due, Comparator.nullsLast(Comparator.naturalOrder()));
            case "", "id" -> Comparator.comparingLong(Task::id);
            default -> throw new IllegalArgumentException("Choose id, priority or due.");
        };
        if (!Set.of("", "all", "pending", "completed", "overdue").contains(status)) {
            throw new IllegalArgumentException("Unknown status.");
        }
        return dao.all().stream()
                .filter(t -> t.name().toLowerCase(Locale.ROOT).contains(query))
                .filter(t -> switch (status) {
                    case "pending" -> !t.completed();
                    case "completed" -> t.completed();
                    case "overdue" -> t.overdue(today);
                    default -> true;
                })
                .sorted(order.thenComparingLong(Task::id))
                .toList();
    }

    public long add(String name, Task.Priority priority, LocalDate due) throws IOException, SQLException {
        return dao.add(new Task(0, name, priority, due, false));
    }

    public void edit(Task original, String name, Task.Priority priority, LocalDate due) throws IOException, SQLException {
        dao.update(new Task(original.id(), name, priority, due, original.completed()));
    }

    public void complete(long id) throws IOException, SQLException {
        dao.update(find(id).complete());
    }

    public void delete(long id) throws IOException, SQLException {
        dao.delete(find(id).id());
    }
}
